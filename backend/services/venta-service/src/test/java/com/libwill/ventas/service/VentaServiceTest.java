package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.ventas.dto.ClienteResumenResponse;
import com.libwill.ventas.dto.ConfirmarReservaStockRequest;
import com.libwill.ventas.dto.CrearVentaItemRequest;
import com.libwill.ventas.dto.CrearVentaRequest;
import com.libwill.ventas.dto.DescuentoStockRequest;
import com.libwill.ventas.dto.ProductoResumenResponse;
import com.libwill.ventas.dto.ReposicionStockRequest;
import com.libwill.ventas.dto.ReservaStockRequest;
import com.libwill.ventas.dto.StockResponse;
import com.libwill.ventas.dto.TerminalPosResumenResponse;
import com.libwill.ventas.dto.TiendaResumenResponse;
import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.entity.CompensacionPendiente;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.EstadoCompensacion;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.entity.MetodoPago;
import com.libwill.ventas.entity.TipoCompensacion;
import com.libwill.ventas.entity.Venta;
import com.libwill.ventas.entity.VentaItem;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.exception.ResourceNotFoundException;
import com.libwill.ventas.repository.CompensacionPendienteRepository;
import com.libwill.ventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.beans.factory.ObjectProvider;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock VentaRepository ventaRepository;
    @Mock ExternalServiceFacade externalServiceFacade;
    @Mock TransactionTemplate transactionTemplate;
    @Mock AuditoriaClientService auditoriaClientService;
    @Mock AsignacionVendedorService asignacionVendedorService;
    @Mock ObjectProvider<ComprobanteService> comprobanteServiceProvider;
    @Mock CompensacionPendienteRepository compensacionPendienteRepository;
    @Mock VentaOperationalMetrics metrics;
    @Mock OutboxService outbox;

    private VentaService ventaService;

    @BeforeEach
    void setUp() {
        ventaService = new VentaService(ventaRepository, externalServiceFacade, transactionTemplate, auditoriaClientService, asignacionVendedorService, comprobanteServiceProvider, compensacionPendienteRepository, metrics, outbox);
        lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
        lenient().doAnswer(invocation -> {
            java.util.function.Consumer<?> callback = invocation.getArgument(0);
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<Object> consumer = (java.util.function.Consumer<Object>) callback;
            consumer.accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    void ventaFisicaDescuentaStock() {
        prepararProductoYStock();
        prepararGuardado();

        var response = ventaService.crear(requestFisica(null));

        assertThat(response.clienteId()).isNull();
        assertThat(response.estado()).isEqualTo(EstadoVenta.CONFIRMADA);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.PAGADO);
        assertThat(response.canalVenta()).isEqualTo(CanalVenta.FISICA);
        assertThat(response.items()).singleElement().satisfies(item -> {
            assertThat(item.lineaId()).isEqualTo("L1");
            assertThat(item.productoId()).isEqualTo(1L);
            assertThat(item.nombreProductoSnapshot()).isEqualTo("Cuaderno");
        });
        verify(externalServiceFacade).descontarStock(any());
        verify(externalServiceFacade, never()).reservarStock(any());
        verify(externalServiceFacade, never()).obtenerCliente(any());
        verify(auditoriaClientService, times(2)).registrar(any());
        verify(outbox).registrar(any(), any(), org.mockito.ArgumentMatchers.eq("VENTA_CREADA"), any());
    }

    @Test
    void createsVentaWithValidClienteFromAuth() {
        when(externalServiceFacade.obtenerCliente(42L)).thenReturn(new ClienteResumenResponse(
                42L, "DNI", "12345678", "Ana", "Perez", null,
                "ana@example.com", "999999999", true
        ));
        prepararProductoYStock();
        prepararGuardado();

        var response = ventaService.crear(requestFisica(42L));

        assertThat(response.clienteId()).isEqualTo(42L);
        verify(externalServiceFacade).obtenerCliente(42L);
    }

    @Test
    void rejectsVentaWhenClienteDoesNotExist() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(tiendaActiva());
        when(externalServiceFacade.validarTerminalParaVenta(1L, 1L)).thenReturn(new TerminalPosResumenResponse(
                1L, 1L, "POS-CAJA-01", "Caja Central 01", true, null, null, null
        ));
        when(externalServiceFacade.obtenerCliente(999L))
                .thenThrow(new ResourceNotFoundException("Cliente no encontrado con id 999"));

        assertThatThrownBy(() -> ventaService.crear(requestFisica(999L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cliente no encontrado");
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void returnsExistingVentaWhenOperacionIdAlreadyExists() {
        Venta existente = ventaConfirmada();
        existente.setId(200L);
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.of(existente));

        var response = ventaService.crear(requestFisica(null));

        assertThat(response.id()).isEqualTo(200L);
        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void operacionConcurrenteConMismoOperacionIdNoDuplicaDescuentoInventario() throws Exception {
        prepararProductoYStock();
        AtomicReference<Venta> ventaPersistida = new AtomicReference<>();
        AtomicLong ids = new AtomicLong(100L);
        Object lock = new Object();
        CountDownLatch inicio = new CountDownLatch(1);

        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenAnswer(invocation -> Optional.ofNullable(ventaPersistida.get()));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta venta = invocation.getArgument(0);
            synchronized (lock) {
                Venta existente = ventaPersistida.get();
                if (existente == null) {
                    venta.setId(ids.getAndIncrement());
                    ventaPersistida.set(venta);
                    return venta;
                }
                if (venta.getId() == null && venta != existente) {
                    throw new DataIntegrityViolationException("operacion_id duplicado");
                }
                return venta;
            }
        });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            var primera = executor.submit(() -> {
                inicio.await();
                return ventaService.crear(requestFisica(null));
            });
            var segunda = executor.submit(() -> {
                inicio.await();
                return ventaService.crear(requestFisica(null));
            });

            inicio.countDown();

            for (var future : List.of(primera, segunda)) {
                try {
                    future.get(3, TimeUnit.SECONDS);
                } catch (Exception ignored) {
                    // Una peticion concurrente puede perder contra la unicidad de operacion_id.
                }
            }
        } finally {
            executor.shutdownNow();
        }

        verify(externalServiceFacade, times(1)).descontarStock(any());
    }

    @Test
    void mantieneLineasRepetidasDelMismoProductoSeparadas() {
        prepararProductoYStock();
        prepararGuardado();

        var response = ventaService.crear(new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.FISICA,
                1L,
                1L,
                null,
                MetodoPago.EFECTIVO,
                null,
                List.of(
                        new CrearVentaItemRequest("L1", 1L, 1),
                        new CrearVentaItemRequest("L2", 1L, 2)
                )
        ));

        assertThat(response.items()).hasSize(2);
        assertThat(response.items()).extracting(item -> item.lineaId()).containsExactly("L1", "L2");
        assertThat(response.items()).extracting(item -> item.cantidad()).containsExactly(1, 2);
        ArgumentCaptor<DescuentoStockRequest> captor = ArgumentCaptor.forClass(DescuentoStockRequest.class);
        verify(externalServiceFacade, times(2)).descontarStock(captor.capture());
        assertThat(captor.getAllValues()).extracting(DescuentoStockRequest::lineaId).containsExactly("L1", "L2");
        assertThat(captor.getAllValues()).extracting(DescuentoStockRequest::cantidad).containsExactly(1, 2);
    }

    @Test
    void ventaOnlineReservaYNoDescuentaStock() {
        prepararProductoYStock();
        when(externalServiceFacade.reservarStock(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 2, 8, 1, true
        ));
        prepararGuardado();

        var response = ventaService.crear(requestOnline());

        assertThat(response.estado()).isEqualTo(EstadoVenta.PENDIENTE_PAGO);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.PENDIENTE);
        assertThat(response.fechaExpiracionReserva()).isNotNull();
        verify(externalServiceFacade).reservarStock(any());
        verify(externalServiceFacade, never()).descontarStock(any());
    }

    @Test
    void falloInventarioEnPrimeraLineaMarcaVentaFallidaSinCompensar() {
        prepararProductoYStock();
        prepararGuardado();
        when(externalServiceFacade.descontarStock(any()))
                .thenThrow(new BusinessException("Inventario rechazo el descuento de stock"));

        assertThatThrownBy(() -> ventaService.crear(requestFisica(null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fallo la operacion de inventario");

        ArgumentCaptor<Venta> ventaCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository, times(2)).save(ventaCaptor.capture());
        assertThat(ventaCaptor.getAllValues().get(1).getEstado()).isEqualTo(EstadoVenta.FALLIDA);
        assertThat(ventaCaptor.getAllValues().get(1).getEstadoPago()).isEqualTo(EstadoPago.FALLIDO);
        verify(externalServiceFacade, never()).reponerStock(any());
    }

    @Test
    void falloInventarioEnLineaPosteriorCompensaDescuentoPrevio() {
        prepararProductoYStock();
        prepararGuardado();
        when(externalServiceFacade.descontarStock(any()))
                .thenReturn(new StockResponse(1L, 1L, 1L, 8, 0, 8, 1, true))
                .thenThrow(new BusinessException("Inventario reporto conflicto de concurrencia al descontar stock"));
        when(externalServiceFacade.reponerStock(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));

        assertThatThrownBy(() -> ventaService.crear(requestFisicaDosLineas()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("conflicto de concurrencia");

        ArgumentCaptor<ReposicionStockRequest> reposicionCaptor = ArgumentCaptor.forClass(ReposicionStockRequest.class);
        verify(externalServiceFacade).reponerStock(reposicionCaptor.capture());
        assertThat(reposicionCaptor.getValue().operacionOrigenId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(reposicionCaptor.getValue().lineaId()).isEqualTo("L1");

        ArgumentCaptor<Venta> ventaCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository, times(2)).save(ventaCaptor.capture());
        assertThat(ventaCaptor.getAllValues().get(1).getEstado()).isEqualTo(EstadoVenta.FALLIDA);
    }

    @Test
    void falloInventarioOnlineEnLineaPosteriorLiberaReservaPrevia() {
        prepararProductoYStock();
        prepararGuardado();
        when(externalServiceFacade.reservarStock(any()))
                .thenReturn(new StockResponse(1L, 1L, 1L, 10, 2, 8, 1, true))
                .thenThrow(new BusinessException("Inventario rechazo la operacion de reserva"));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));

        assertThatThrownBy(() -> ventaService.crear(requestOnlineDosLineas()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fallo la operacion de inventario");

        ArgumentCaptor<ReservaStockRequest> liberacionCaptor = ArgumentCaptor.forClass(ReservaStockRequest.class);
        verify(externalServiceFacade).liberarReserva(liberacionCaptor.capture());
        assertThat(liberacionCaptor.getValue().lineaId()).isEqualTo("L1");

        ArgumentCaptor<Venta> ventaCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository, times(2)).save(ventaCaptor.capture());
        assertThat(ventaCaptor.getAllValues().get(1).getEstado()).isEqualTo(EstadoVenta.FALLIDA);
    }

    @Test
    void compensacionFallidaDejaVentaEnCompensacionPendiente() {
        prepararProductoYStock();
        prepararGuardado();
        when(externalServiceFacade.descontarStock(any()))
                .thenReturn(new StockResponse(1L, 1L, 1L, 8, 0, 8, 1, true))
                .thenThrow(new BusinessException("Inventario rechazo el descuento de stock"));
        when(externalServiceFacade.reponerStock(any()))
                .thenThrow(new BusinessException("Inventario no pudo compensar"));

        assertThatThrownBy(() -> ventaService.crear(requestFisicaDosLineas()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fallo la operacion de inventario");

        ArgumentCaptor<Venta> ventaCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository, times(2)).save(ventaCaptor.capture());
        assertThat(ventaCaptor.getAllValues().get(1).getEstado()).isEqualTo(EstadoVenta.COMPENSACION_PENDIENTE);
        ArgumentCaptor<CompensacionPendiente> compensacionCaptor = ArgumentCaptor.forClass(CompensacionPendiente.class);
        verify(compensacionPendienteRepository).save(compensacionCaptor.capture());
        assertThat(compensacionCaptor.getValue().getEstado()).isEqualTo(EstadoCompensacion.PENDIENTE);
        assertThat(compensacionCaptor.getValue().getTipo()).isEqualTo(TipoCompensacion.REPONER_STOCK);
        assertThat(compensacionCaptor.getValue().getLineaId()).isEqualTo("L1");
        verify(metrics).compensacionFallida();
        verify(metrics).ventaFallida();
    }

    @Test
    void reintentoCompensacionPendienteResuelveYMarcaVentaFallida() {
        CompensacionPendiente pendiente = CompensacionPendiente.builder()
                .id(7L)
                .ventaId(100L)
                .operacionId("COMPENSACION-venta-op-L1")
                .operacionOrigenId("11111111-1111-1111-1111-111111111111")
                .lineaId("L1")
                .productoId(1L)
                .tiendaId(1L)
                .cantidad(2)
                .tipo(TipoCompensacion.REPONER_STOCK)
                .estado(EstadoCompensacion.PENDIENTE)
                .intentos(1)
                .fechaCreacion(LocalDateTime.now())
                .build();
        Venta venta = ventaConfirmada();
        venta.setEstado(EstadoVenta.COMPENSACION_PENDIENTE);
        venta.setEstadoPago(EstadoPago.FALLIDO);
        when(compensacionPendienteRepository.findById(7L)).thenReturn(Optional.of(pendiente));
        when(compensacionPendienteRepository.save(any(CompensacionPendiente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(compensacionPendienteRepository.existsByVentaIdAndEstado(100L, EstadoCompensacion.PENDIENTE)).thenReturn(false);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(externalServiceFacade.reponerStock(any())).thenReturn(new StockResponse(1L, 1L, 1L, 12, 0, 12, 1, true));

        var response = ventaService.reintentarCompensacion(7L, authJwt("ROLE_ADMIN", null, List.of()));

        assertThat(response.estado()).isEqualTo(EstadoCompensacion.RESUELTA);
        assertThat(response.intentos()).isEqualTo(2);
        assertThat(venta.getEstado()).isEqualTo(EstadoVenta.FALLIDA);
        verify(metrics).compensacionExitosa();
        verify(outbox).registrar(any(), any(), org.mockito.ArgumentMatchers.eq("COMPENSACION_RESUELTA"), any());
    }

    @Test
    void reintentoAutomaticoRespetaBackoffYReintentaElegibles() {
        CompensacionPendiente elegible = CompensacionPendiente.builder()
                .id(7L)
                .ventaId(100L)
                .operacionId("COMPENSACION-venta-op-L1")
                .operacionOrigenId("11111111-1111-1111-1111-111111111111")
                .lineaId("L1")
                .productoId(1L)
                .tiendaId(1L)
                .cantidad(2)
                .tipo(TipoCompensacion.REPONER_STOCK)
                .estado(EstadoCompensacion.PENDIENTE)
                .intentos(1)
                .fechaCreacion(LocalDateTime.now().minusMinutes(10))
                .fechaUltimoIntento(LocalDateTime.now().minusMinutes(10))
                .build();
        CompensacionPendiente enBackoff = CompensacionPendiente.builder()
                .id(8L)
                .ventaId(101L)
                .operacionId("COMPENSACION-venta-op-L2")
                .operacionOrigenId("22222222-2222-2222-2222-222222222222")
                .lineaId("L2")
                .productoId(2L)
                .tiendaId(1L)
                .cantidad(1)
                .tipo(TipoCompensacion.REPONER_STOCK)
                .estado(EstadoCompensacion.PENDIENTE)
                .intentos(1)
                .fechaCreacion(LocalDateTime.now())
                .fechaUltimoIntento(LocalDateTime.now())
                .build();
        Venta venta = ventaConfirmada();
        venta.setEstado(EstadoVenta.COMPENSACION_PENDIENTE);
        venta.setEstadoPago(EstadoPago.FALLIDO);
        when(compensacionPendienteRepository.findByEstado(EstadoCompensacion.PENDIENTE)).thenReturn(List.of(elegible, enBackoff));
        when(compensacionPendienteRepository.save(any(CompensacionPendiente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(compensacionPendienteRepository.existsByVentaIdAndEstado(100L, EstadoCompensacion.PENDIENTE)).thenReturn(false);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(externalServiceFacade.reponerStock(any())).thenReturn(new StockResponse(1L, 1L, 1L, 12, 0, 12, 1, true));

        var response = ventaService.reintentarCompensacionesPendientesAutomatico();

        assertThat(response.candidatas()).isEqualTo(2);
        assertThat(response.reintentadas()).isEqualTo(1);
        assertThat(response.resueltas()).isEqualTo(1);
        assertThat(response.omitidasPorBackoff()).isEqualTo(1);
        assertThat(elegible.getEstado()).isEqualTo(EstadoCompensacion.RESUELTA);
        verify(metrics).compensacionExitosa();
        verify(outbox).registrar(any(), any(), org.mockito.ArgumentMatchers.eq("COMPENSACION_RESUELTA"), any());
    }

    @Test
    void repetirOperacionFallidaNoCreaVentaDuplicada() {
        Venta fallida = ventaConfirmada();
        fallida.setEstado(EstadoVenta.FALLIDA);
        fallida.setEstadoPago(EstadoPago.FALLIDO);
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.of(fallida));

        assertThatThrownBy(() -> ventaService.crear(requestFisica(null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("No se crea una venta duplicada");

        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void rechazaVentaFisicaSinTerminal() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(tiendaActiva());

        assertThatThrownBy(() -> ventaService.crear(new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.FISICA,
                1L,
                null,
                null,
                MetodoPago.EFECTIVO,
                null,
                List.of(new CrearVentaItemRequest("L1", 1L, 1))
        )))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("terminalId es obligatorio");

        verify(externalServiceFacade, never()).validarTerminalParaVenta(any(), any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void rechazaVentaFisicaConTerminalInvalida() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(tiendaActiva());
        when(externalServiceFacade.validarTerminalParaVenta(1L, 999L))
                .thenThrow(new ResourceNotFoundException("Terminal 999 no encontrada"));

        assertThatThrownBy(() -> ventaService.crear(new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.FISICA,
                1L,
                999L,
                null,
                MetodoPago.EFECTIVO,
                null,
                List.of(new CrearVentaItemRequest("L1", 1L, 1))
        )))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Terminal 999");

        verify(ventaRepository, never()).save(any());
    }

    @Test
    void rechazaVentaOnlineConTerminal() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(tiendaActiva());

        assertThatThrownBy(() -> ventaService.crear(new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.ONLINE,
                1L,
                1L,
                null,
                MetodoPago.TARJETA,
                null,
                List.of(new CrearVentaItemRequest("L1", 1L, 1))
        )))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("online no debe incluir terminalId");

        verify(ventaRepository, never()).save(any());
    }

    @Test
    void rechazaVentaOnlineEnTiendaOffline() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(new TiendaResumenResponse(
                1L, "TDA-001", "LibWill Central", "OFFLINE", false, true
        ));

        assertThatThrownBy(() -> ventaService.crear(requestOnline()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no atiende ventas online");

        verify(ventaRepository, never()).save(any());
    }

    @Test
    void rechazaVentaOnlineDeProductoNoVisibleWeb() {
        prepararProductoYStock(false);

        assertThatThrownBy(() -> ventaService.crear(requestOnline()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no esta disponible para venta online");

        verify(externalServiceFacade, never()).reservarStock(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void clienteNoPuedeRegistrarVentaFisica() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.crear(requestFisica(null), auth("ROLE_CLIENTE")))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("vendedor");

        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void vendedorNoPuedeRegistrarVentaOnline() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.crear(requestOnline(), auth("ROLE_VENDEDOR")))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("cliente");

        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void vendedorPuedeRegistrarVentaFisicaEnSuTienda() {
        prepararProductoYStock();
        prepararGuardado();

        var response = ventaService.crear(requestFisica(null), authJwt("ROLE_VENDEDOR", null, List.of(1L)));

        assertThat(response.estado()).isEqualTo(EstadoVenta.CONFIRMADA);
        verify(externalServiceFacade).descontarStock(any());
    }

    @Test
    void vendedorNoPuedeRegistrarVentaFisicaFueraDeSusTiendas() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.crear(requestFisica(null), authJwt("ROLE_VENDEDOR", null, List.of(2L))))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("alcance de tienda");

        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void clientePuedeRegistrarVentaOnlineConSuClienteId() {
        when(externalServiceFacade.obtenerCliente(42L)).thenReturn(new ClienteResumenResponse(
                42L, "DNI", "12345678", "Ana", "Perez", null,
                "ana@example.com", "999999999", true
        ));
        prepararProductoYStock();
        when(externalServiceFacade.reservarStock(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 2, 8, 1, true
        ));
        prepararGuardado();

        var response = ventaService.crear(requestOnline(42L), authJwt("ROLE_CLIENTE", 42L, List.of()));

        assertThat(response.clienteId()).isEqualTo(42L);
        assertThat(response.estado()).isEqualTo(EstadoVenta.PENDIENTE_PAGO);
        verify(externalServiceFacade).reservarStock(any());
    }

    @Test
    void repartidorNoPuedeComprarAunqueConserveRolCliente() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.empty());
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256")
                .claim("sub", "repartidor").claim("roles", List.of("ROLE_CLIENTE", "ROLE_REPARTIDOR"))
                .claim("usuarioId", 10L).claim("clienteId", 42L).claim("tiendaIds", List.of()).build();
        var auth = new JwtAuthenticationToken(jwt, List.of(
                new SimpleGrantedAuthority("ROLE_CLIENTE"), new SimpleGrantedAuthority("ROLE_REPARTIDOR")));

        assertThatThrownBy(() -> ventaService.crear(requestOnline(42L), auth))
                .isInstanceOf(AccessDeniedException.class).hasMessageContaining("repartidor");
        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
    }

    @Test
    void clienteNoPuedeRegistrarVentaOnlineConClienteAjeno() {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.crear(requestOnline(99L), authJwt("ROLE_CLIENTE", 42L, List.of())))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("propio clienteId");

        verify(externalServiceFacade, never()).validarTiendaParaVenta(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void adminTiendaNoPuedeConfirmarVentaDeTiendaAjena() {
        Venta venta = ventaPendientePago();
        venta.setTiendaId(2L);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> ventaService.confirmarPago(100L, authJwt("ROLE_ADMIN_TIENDA", null, List.of(1L))))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("alcance de tienda");

        verify(externalServiceFacade, never()).confirmarReserva(any());
    }

    @Test
    void clienteNoPuedeConfirmarPago() {
        Venta venta = ventaPendientePago();
        venta.setClienteId(42L);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> ventaService.confirmarPago(100L, authJwt("ROLE_CLIENTE", 42L, List.of())))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("confirmar pago");

        verify(externalServiceFacade, never()).confirmarReserva(any());
    }

    @Test
    void clientePuedeAnularVentaOnlinePropiaPendiente() {
        Venta venta = ventaPendientePago();
        venta.setClienteId(42L);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.anular(100L, authJwt("ROLE_CLIENTE", 42L, List.of()));

        assertThat(response.estado()).isEqualTo(EstadoVenta.ANULADA);
        verify(externalServiceFacade).liberarReserva(any());
    }

    @Test
    void clienteNoPuedeAnularVentaAjena() {
        Venta venta = ventaPendientePago();
        venta.setClienteId(99L);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> ventaService.anular(100L, authJwt("ROLE_CLIENTE", 42L, List.of())))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("no tiene alcance");

        verify(externalServiceFacade, never()).liberarReserva(any());
    }

    @Test
    void confirmarPagoOnlineConfirmaReserva() {
        Venta venta = ventaPendientePago();
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(externalServiceFacade.confirmarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 8, 0, 8, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.confirmarPago(100L);

        assertThat(response.estado()).isEqualTo(EstadoVenta.CONFIRMADA);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.PAGADO);
        assertThat(response.fechaPago()).isNotNull();
        ArgumentCaptor<ConfirmarReservaStockRequest> captor = ArgumentCaptor.forClass(ConfirmarReservaStockRequest.class);
        verify(externalServiceFacade).confirmarReserva(captor.capture());
        assertThat(captor.getValue().lineaId()).isEqualTo("L1");
        assertThat(captor.getValue().operacionOrigenId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        verify(outbox).registrar(any(), any(), org.mockito.ArgumentMatchers.eq("VENTA_CONFIRMADA"), any());
    }

    @Test
    void expirarReservaOnlineLiberaReserva() {
        Venta venta = ventaPendientePago();
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.expirarReserva(100L);

        assertThat(response.estado()).isEqualTo(EstadoVenta.EXPIRADA);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.EXPIRADO);
        ArgumentCaptor<ReservaStockRequest> captor = ArgumentCaptor.forClass(ReservaStockRequest.class);
        verify(externalServiceFacade).liberarReserva(captor.capture());
        assertThat(captor.getValue().lineaId()).isEqualTo("L1");
    }

    @Test
    void anulaVentaConfirmadaReponiendoStock() {
        Venta venta = ventaConfirmada();
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(externalServiceFacade.reponerStock(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 12, 0, 12, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.anular(100L);

        assertThat(response.estado()).isEqualTo(EstadoVenta.ANULADA);
        ArgumentCaptor<ReposicionStockRequest> captor = ArgumentCaptor.forClass(ReposicionStockRequest.class);
        verify(externalServiceFacade).reponerStock(captor.capture());
        verify(auditoriaClientService).registrar(any());
        assertThat(captor.getValue().operacionId()).hasSize(36);
        assertThat(captor.getValue().operacionOrigenId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(captor.getValue().lineaId()).isEqualTo("L1");
        assertThat(captor.getValue().productoId()).isEqualTo(1L);
        assertThat(captor.getValue().tiendaId()).isEqualTo(1L);
        assertThat(captor.getValue().cantidad()).isEqualTo(2);
    }

    @Test
    void anularVentaPendienteLiberaReserva() {
        Venta venta = ventaPendientePago();
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.anular(100L);

        assertThat(response.estado()).isEqualTo(EstadoVenta.ANULADA);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.FALLIDO);
        verify(externalServiceFacade).liberarReserva(any());
        verify(externalServiceFacade, never()).reponerStock(any());
    }

    @Test
    void anularVentaYaAnuladaNoReponeStockOtraVez() {
        Venta venta = ventaConfirmada();
        venta.setEstado(EstadoVenta.ANULADA);
        when(ventaRepository.findById(100L)).thenReturn(Optional.of(venta));

        var response = ventaService.anular(100L);

        assertThat(response.estado()).isEqualTo(EstadoVenta.ANULADA);
        verify(externalServiceFacade, never()).reponerStock(any());
        verify(externalServiceFacade, never()).liberarReserva(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void expirarReservasVencidasLiberaReservaYMarcaExpirada() {
        Venta venta = ventaPendientePagoVencida();
        when(ventaRepository.findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
                any(), any(), any(), any()
        )).thenReturn(List.of(venta));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = ventaService.expirarReservasVencidas();

        assertThat(response.ventasProcesadas()).isEqualTo(1);
        assertThat(response.ventasExpiradas()).isEqualTo(1);
        assertThat(response.ventasConError()).isZero();
        assertThat(venta.getEstado()).isEqualTo(EstadoVenta.EXPIRADA);
        assertThat(venta.getEstadoPago()).isEqualTo(EstadoPago.EXPIRADO);
        verify(externalServiceFacade).liberarReserva(any());
    }

    @Test
    void expirarReservasVencidasNoTocaVentaNoVencida() {
        when(ventaRepository.findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
                any(), any(), any(), any()
        )).thenReturn(List.of());

        var response = ventaService.expirarReservasVencidas();

        assertThat(response.ventasProcesadas()).isZero();
        assertThat(response.ventasExpiradas()).isZero();
        assertThat(response.ventasConError()).isZero();
        verify(externalServiceFacade, never()).liberarReserva(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void expirarReservasVencidasNoTocaVentaConfirmadaAunqueAparezcaEnConsulta() {
        Venta venta = ventaPendientePagoVencida();
        venta.setEstado(EstadoVenta.CONFIRMADA);
        venta.setEstadoPago(EstadoPago.PAGADO);
        when(ventaRepository.findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
                any(), any(), any(), any()
        )).thenReturn(List.of(venta));

        var response = ventaService.expirarReservasVencidas();

        assertThat(response.ventasProcesadas()).isEqualTo(1);
        assertThat(response.ventasExpiradas()).isZero();
        verify(externalServiceFacade, never()).liberarReserva(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void dobleEjecucionDeExpiracionNoLiberaDosVeces() {
        Venta venta = ventaPendientePagoVencida();
        when(ventaRepository.findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
                any(), any(), any(), any()
        )).thenReturn(List.of(venta), List.of(venta));
        when(externalServiceFacade.liberarReserva(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ventaService.expirarReservasVencidas();
        var segunda = ventaService.expirarReservasVencidas();

        assertThat(segunda.ventasProcesadas()).isEqualTo(1);
        assertThat(segunda.ventasExpiradas()).isZero();
        verify(externalServiceFacade, times(1)).liberarReserva(any());
    }

    private CrearVentaRequest requestFisica(Long clienteId) {
        return new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.FISICA,
                1L,
                1L,
                clienteId,
                MetodoPago.EFECTIVO,
                null,
                List.of(new CrearVentaItemRequest("L1", 1L, 2))
        );
    }

    private CrearVentaRequest requestOnline() {
        return requestOnline(null);
    }

    private CrearVentaRequest requestOnline(Long clienteId) {
        return new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.ONLINE,
                1L,
                null,
                clienteId,
                MetodoPago.TARJETA,
                null,
                List.of(new CrearVentaItemRequest("L1", 1L, 2))
        );
    }

    private CrearVentaRequest requestFisicaDosLineas() {
        return new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.FISICA,
                1L,
                1L,
                null,
                MetodoPago.EFECTIVO,
                null,
                List.of(
                        new CrearVentaItemRequest("L1", 1L, 1),
                        new CrearVentaItemRequest("L2", 1L, 1)
                )
        );
    }

    private CrearVentaRequest requestOnlineDosLineas() {
        return new CrearVentaRequest(
                "11111111-1111-1111-1111-111111111111",
                CanalVenta.ONLINE,
                1L,
                null,
                null,
                MetodoPago.TARJETA,
                null,
                List.of(
                        new CrearVentaItemRequest("L1", 1L, 1),
                        new CrearVentaItemRequest("L2", 1L, 1)
                )
        );
    }

    private void prepararProductoYStock() {
        prepararProductoYStock(true);
    }

    private void prepararProductoYStock(boolean visibleWeb) {
        when(ventaRepository.findByOperacionId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.empty());
        when(externalServiceFacade.validarTiendaParaVenta(1L)).thenReturn(tiendaActiva());
        lenient().when(externalServiceFacade.validarTerminalParaVenta(1L, 1L)).thenReturn(new TerminalPosResumenResponse(
                1L, 1L, "POS-CAJA-01", "Caja Central 01", true, null, null, null
        ));
        when(externalServiceFacade.obtenerProducto(1L)).thenReturn(new ProductoResumenResponse(
                1L,
                "Cuaderno",
                "CUAD-001",
                new BigDecimal("10.00"),
                true,
                visibleWeb,
                1L
        ));
        lenient().when(externalServiceFacade.obtenerStock(1L, 1L)).thenReturn(new StockResponse(
                1L, 1L, 1L, 10, 0, 10, 1, true
        ));
        lenient().when(externalServiceFacade.descontarStock(any())).thenReturn(new StockResponse(
                1L, 1L, 1L, 8, 0, 8, 1, true
        ));
    }

    private TiendaResumenResponse tiendaActiva() {
        return new TiendaResumenResponse(
                1L,
                "TDA-001",
                "LibWill Central",
                "ACTIVA",
                true,
                true
        );
    }

    private UsernamePasswordAuthenticationToken auth(String role) {
        return new UsernamePasswordAuthenticationToken(
                "usuario",
                "N/A",
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private JwtAuthenticationToken authJwt(String role, Long clienteId, List<Long> tiendaIds) {
        Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("sub", "usuario");
        claims.put("roles", List.of(role));
        claims.put("usuarioId", 10L);
        claims.put("tiendaIds", tiendaIds);
        if (clienteId != null) {
            claims.put("clienteId", clienteId);
        }
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .claims(values -> values.putAll(claims))
                .build();
        return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority(role)));
    }

    private void prepararGuardado() {
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta venta = invocation.getArgument(0);
            venta.setId(100L);
            return venta;
        });
    }

    private Venta ventaConfirmada() {
        Venta venta = Venta.builder()
                .id(100L)
                .operacionId("11111111-1111-1111-1111-111111111111")
                .tiendaId(1L)
                .terminalId(1L)
                .fechaVenta(LocalDateTime.now())
                .canalVenta(CanalVenta.FISICA)
                .estadoPago(EstadoPago.PAGADO)
                .fechaPago(LocalDateTime.now())
                .subtotal(new BigDecimal("20.00"))
                .igv(new BigDecimal("3.60"))
                .total(new BigDecimal("23.60"))
                .metodoPago(MetodoPago.EFECTIVO)
                .estado(EstadoVenta.CONFIRMADA)
                .build();
        venta.agregarItem(VentaItem.builder()
                .id(10L)
                .lineaId("L1")
                .productoId(1L)
                .nombreProductoSnapshot("Cuaderno")
                .cantidad(2)
                .precioUnitario(new BigDecimal("10.00"))
                .subtotal(new BigDecimal("20.00"))
                .build());
        return venta;
    }

    private Venta ventaPendientePago() {
        Venta venta = ventaConfirmada();
        venta.setCanalVenta(CanalVenta.ONLINE);
        venta.setEstado(EstadoVenta.PENDIENTE_PAGO);
        venta.setEstadoPago(EstadoPago.PENDIENTE);
        venta.setFechaPago(null);
        venta.setFechaExpiracionReserva(LocalDateTime.now().plusHours(1));
        return venta;
    }

    private Venta ventaPendientePagoVencida() {
        Venta venta = ventaPendientePago();
        venta.setFechaExpiracionReserva(LocalDateTime.now().minusMinutes(1));
        return venta;
    }
}
