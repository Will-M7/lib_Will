package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.libwill.ventas.config.PagosStorageProperties;
import com.libwill.ventas.client.AuditoriaClient;
import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.*;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.repository.PagoVentaRepository;
import com.libwill.ventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.unit.DataSize;
import org.springframework.beans.factory.ObjectProvider;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock PagoVentaRepository pagoRepository;
    @Mock VentaRepository ventaRepository;
    @Mock VentaService ventaService;
    @Mock AuditoriaClientService auditoria;
    @Mock AuditoriaClient auditoriaClient;
    @Mock ObjectProvider<ComprobanteService> comprobanteServiceProvider;
    @Mock DeliveryIntegrationService deliveryIntegration;
    @Mock OutboxService outbox;

    @TempDir
    java.nio.file.Path tempDir;

    private PagoService pagoService;

    @BeforeEach
    void setUp() {
        pagoService = new PagoService(
                pagoRepository,
                ventaRepository,
                ventaService,
                auditoria,
                new PagosStorageProperties(tempDir.toString(), DataSize.ofMegabytes(5)),
                comprobanteServiceProvider,
                deliveryIntegration,
                outbox
        );
    }

    @Test
    void clienteRegistraPagoDeVentaOnlinePropia() {
        Venta venta = ventaPendiente();
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));
        when(pagoRepository.existsByVentaIdAndActivoTrueAndEstadoPagoIn(eq(10L), any())).thenReturn(false);
        when(pagoRepository.save(any(PagoVenta.class))).thenAnswer(invocation -> {
            PagoVenta pago = invocation.getArgument(0);
            pago.setId(99L);
            return pago;
        });

        PagoResponse response = pagoService.registrar(10L, request("op-pago-1", "118.00"), authCliente(7L));

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.estadoPago()).isEqualTo(EstadoPago.PENDIENTE);
        assertThat(response.metodoPago()).isEqualTo(MetodoPago.YAPE);
        verify(auditoria).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void clienteNoRegistraPagoDeVentaAjena() {
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(ventaPendiente()));

        assertThatThrownBy(() -> pagoService.registrar(10L, request("op-pago-1", "118.00"), authCliente(99L)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("cliente autenticado");
    }

    @Test
    void rechazaPagoDeVentaNoPendiente() {
        Venta venta = ventaPendiente();
        venta.setEstado(EstadoVenta.CONFIRMADA);
        venta.setEstadoPago(EstadoPago.PAGADO);
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> pagoService.registrar(10L, request("op-pago-1", "118.00"), authCliente(7L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("pendientes de pago");
    }

    @Test
    void rechazaMontoIncorrecto() {
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(ventaPendiente()));

        assertThatThrownBy(() -> pagoService.registrar(10L, request("op-pago-1", "100.00"), authCliente(7L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("coincidir exactamente");
    }

    @Test
    void subirArchivoInvalidoPorContentType() {
        PagoVenta pago = pago(EstadoPago.PENDIENTE);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));
        MockMultipartFile archivo = new MockMultipartFile("archivo", "voucher.txt", "text/plain", "x".getBytes());

        assertThatThrownBy(() -> pagoService.subirComprobante(99L, archivo, authCliente(7L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Tipo de archivo");
        verify(auditoria).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void subirArchivoInvalidoPorTamano() {
        PagoService serviceConLimiteBajo = new PagoService(
                pagoRepository,
                ventaRepository,
                ventaService,
                auditoria,
                new PagosStorageProperties(tempDir.toString(), DataSize.ofBytes(1)),
                comprobanteServiceProvider,
                deliveryIntegration,
                outbox
        );
        PagoVenta pago = pago(EstadoPago.PENDIENTE);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));
        MockMultipartFile archivo = new MockMultipartFile("archivo", "voucher.png", "image/png", new byte[] {1, 2});

        assertThatThrownBy(() -> serviceConLimiteBajo.subirComprobante(99L, archivo, authCliente(7L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("tamano maximo");
    }

    @Test
    void aprobarPorAdminConfirmaVenta() {
        PagoVenta pago = pago(EstadoPago.EN_REVISION);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));

        assertThatThrownBy(() -> pagoService.aprobar(99L, new RevisarPagoRequest("ok"), authAdmin()))
                .isInstanceOf(AccessDeniedException.class);
        verify(ventaService, never()).confirmarPago(10L);
    }

    @Test
    void aprobarPorAdminDisparaComprobanteAutomatico() {
        PagoVenta pago = pago(EstadoPago.EN_REVISION);
        ComprobanteService comprobanteService = mock(ComprobanteService.class);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));

        assertThatThrownBy(() -> pagoService.aprobar(99L, new RevisarPagoRequest("ok"), authAdmin()))
                .isInstanceOf(AccessDeniedException.class);
        verify(comprobanteService, never()).generarAutomaticoSiCorresponde(eq(10L), eq(TipoComprobante.BOLETA), any());
    }

    @Test
    void vendedorFueraDeTiendaNoAprueba() {
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago(EstadoPago.EN_REVISION)));

        assertThatThrownBy(() -> pagoService.aprobar(99L, new RevisarPagoRequest("ok"), authVendedor(List.of(2L))))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("alcance de tienda");
    }

    @Test
    void clienteNoApruebaPago() {
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago(EstadoPago.EN_REVISION)));

        assertThatThrownBy(() -> pagoService.aprobar(99L, new RevisarPagoRequest("ok"), authCliente(7L)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permisos");
    }

    @Test
    void vendedorAsignadoApruebaPagoYRegistraOutbox() {
        PagoVenta pago = pago(EstadoPago.EN_REVISION);
        Venta asignada = ventaPendiente();
        asignada.setVendedorAsignadoId(11L);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(asignada));
        when(pagoRepository.save(pago)).thenReturn(pago);

        PagoResponse response = pagoService.aprobar(99L, new RevisarPagoRequest("ok"), authVendedor(List.of(1L)));

        assertThat(response.estadoPago()).isEqualTo(EstadoPago.APROBADO);
        verify(ventaService).confirmarPago(10L);
        verify(outbox).registrar(any(), any(), eq("PAGO_APROBADO"), any());
        verify(deliveryIntegration).activarBestEffort(10L);
    }

    @Test
    void rechazarDejaPagoRechazadoYPermiteNuevoPagoLuego() {
        PagoVenta pago = pago(EstadoPago.EN_REVISION);
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));
        when(pagoRepository.save(pago)).thenReturn(pago);
        Venta asignada = ventaPendiente();
        asignada.setVendedorAsignadoId(11L);
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(asignada));

        PagoResponse rechazado = pagoService.rechazar(99L, new RevisarPagoRequest("No coincide"), authVendedor(List.of(1L)));

        assertThat(rechazado.estadoPago()).isEqualTo(EstadoPago.RECHAZADO);
        Venta venta = ventaPendiente();
        when(pagoRepository.findByOperacionId("op-pago-2")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));
        when(pagoRepository.existsByVentaIdAndActivoTrueAndEstadoPagoIn(eq(10L), any())).thenReturn(false);
        when(pagoRepository.save(any(PagoVenta.class))).thenAnswer(invocation -> {
            PagoVenta nuevo = invocation.getArgument(0);
            nuevo.setId(100L);
            return nuevo;
        });

        PagoResponse nuevo = pagoService.registrar(10L, request("op-pago-2", "118.00"), authCliente(7L));

        assertThat(nuevo.id()).isEqualTo(100L);
    }

    @Test
    void auditoriaCaidaNoRompeRegistroPago() {
        Venta venta = ventaPendiente();
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.empty());
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));
        when(pagoRepository.existsByVentaIdAndActivoTrueAndEstadoPagoIn(eq(10L), any())).thenReturn(false);
        when(pagoRepository.save(any(PagoVenta.class))).thenAnswer(invocation -> {
            PagoVenta pago = invocation.getArgument(0);
            pago.setId(99L);
            return pago;
        });
        PagoService serviceConAuditoriaReal = new PagoService(
                pagoRepository,
                ventaRepository,
                ventaService,
                new AuditoriaClientService(auditoriaClient),
                new PagosStorageProperties(tempDir.toString(), DataSize.ofMegabytes(5)),
                comprobanteServiceProvider,
                deliveryIntegration,
                outbox
        );
        doThrow(new RuntimeException("auditoria caida")).when(auditoriaClient).registrar(any(AuditoriaEventoRequest.class));

        PagoResponse response = serviceConAuditoriaReal.registrar(10L, request("op-pago-1", "118.00"), authCliente(7L));

        assertThat(response.id()).isEqualTo(99L);
    }

    @Test
    void idempotenciaPorOperacionIdDevuelvePagoExistente() {
        when(pagoRepository.findByOperacionId("op-pago-1")).thenReturn(Optional.of(pago(EstadoPago.PENDIENTE)));

        PagoResponse response = pagoService.registrar(10L, request("op-pago-1", "118.00"), authCliente(7L));

        assertThat(response.id()).isEqualTo(99L);
        verify(ventaRepository, never()).findById(any());
    }

    @Test
    void descargaComprobanteRespetaPermisoDeClientePropio() throws Exception {
        java.nio.file.Path archivo = tempDir.resolve("voucher.pdf");
        Files.write(archivo, "PDF".getBytes());
        PagoVenta pago = pago(EstadoPago.EN_REVISION);
        pago.setComprobanteArchivoPath(archivo.toString());
        pago.setComprobanteArchivoNombre("voucher.pdf");
        pago.setComprobanteContentType("application/pdf");
        when(pagoRepository.findById(99L)).thenReturn(Optional.of(pago));

        PagoService.ComprobanteDescarga descarga = pagoService.obtenerComprobante(99L, authCliente(7L));

        assertThat(descarga.filename()).isEqualTo("voucher.pdf");
        assertThat(descarga.resource().exists()).isTrue();
    }

    private RegistrarPagoRequest request(String operacionId, String monto) {
        return new RegistrarPagoRequest(MetodoPago.YAPE, new BigDecimal(monto), "PEN", "YAPE-123", "Pago demo", operacionId);
    }

    private Venta ventaPendiente() {
        return Venta.builder()
                .id(10L)
                .operacionId("venta-op")
                .clienteId(7L)
                .tiendaId(1L)
                .fechaVenta(LocalDateTime.now())
                .canalVenta(CanalVenta.ONLINE)
                .estado(EstadoVenta.PENDIENTE_PAGO)
                .estadoPago(EstadoPago.PENDIENTE)
                .metodoPago(MetodoPago.YAPE)
                .subtotal(new BigDecimal("100.00"))
                .igv(new BigDecimal("18.00"))
                .total(new BigDecimal("118.00"))
                .build();
    }

    private PagoVenta pago(EstadoPago estado) {
        return PagoVenta.builder()
                .id(99L)
                .ventaId(10L)
                .clienteId(7L)
                .tiendaId(1L)
                .metodoPago(MetodoPago.YAPE)
                .estadoPago(estado)
                .monto(new BigDecimal("118.00"))
                .moneda("PEN")
                .fechaRegistro(LocalDateTime.now())
                .operacionId("op-pago-1")
                .activo(true)
                .build();
    }

    private JwtAuthenticationToken authCliente(Long clienteId) {
        return auth("cliente", List.of("ROLE_CLIENTE"), 13L, clienteId, List.of());
    }

    private JwtAuthenticationToken authAdmin() {
        return auth("admin", List.of("ROLE_ADMIN"), 10L, null, List.of());
    }

    private JwtAuthenticationToken authVendedor(List<Long> tiendaIds) {
        return auth("vendedor", List.of("ROLE_VENDEDOR"), 11L, null, tiendaIds);
    }

    private JwtAuthenticationToken auth(String sub, List<String> roles, Long usuarioId, Long clienteId, List<Long> tiendaIds) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", sub);
        claims.put("roles", roles);
        claims.put("usuarioId", usuarioId);
        claims.put("tiendaIds", tiendaIds);
        if (clienteId != null) {
            claims.put("clienteId", clienteId);
        }
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .claims(values -> values.putAll(claims))
                .build();
        return new JwtAuthenticationToken(jwt, roles.stream().map(SimpleGrantedAuthority::new).toList(), sub);
    }
}
