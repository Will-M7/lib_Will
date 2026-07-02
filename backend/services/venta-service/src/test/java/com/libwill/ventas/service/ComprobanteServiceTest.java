package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.libwill.ventas.client.AuditoriaClient;
import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.*;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.repository.ComprobanteVentaRepository;
import com.libwill.ventas.repository.SerieComprobanteRepository;
import com.libwill.ventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class ComprobanteServiceTest {
    @Mock ComprobanteVentaRepository comprobanteRepository;
    @Mock SerieComprobanteRepository serieRepository;
    @Mock VentaRepository ventaRepository;
    @Mock ExternalServiceFacade external;
    @Mock AuditoriaClientService auditoria;
    @Mock AuditoriaClient auditoriaClient;
    @Mock OutboxService outbox;

    private ComprobanteService comprobanteService;

    @BeforeEach
    void setUp() {
        comprobanteService = new ComprobanteService(comprobanteRepository, serieRepository, ventaRepository, external, auditoria, outbox);
    }

    @Test
    void generaComprobanteDeVentaFisicaConfirmada() {
        Venta venta = ventaConfirmada(CanalVenta.FISICA);
        prepararGeneracion(venta, TipoComprobante.TICKET, "T001");

        ComprobanteResponse response = comprobanteService.generar(10L, new GenerarComprobanteRequest(TipoComprobante.TICKET, "op-comp-1"), authAdmin());

        assertThat(response.tipoComprobante()).isEqualTo(TipoComprobante.TICKET);
        assertThat(response.serie()).isEqualTo("T001");
        assertThat(response.numero()).isEqualTo("00000001");
        assertThat(response.estadoComprobante()).isEqualTo(EstadoComprobante.GENERADO);
        assertThat(response.subtotal()).isEqualByComparingTo("100.00");
        assertThat(response.igv()).isEqualByComparingTo("18.00");
        assertThat(response.total()).isEqualByComparingTo("118.00");
        verify(outbox).registrar(any(), any(), org.mockito.ArgumentMatchers.eq("COMPROBANTE_GENERADO"), any());
    }

    @Test
    void noGeneraComprobanteDeVentaPendiente() {
        Venta venta = ventaConfirmada(CanalVenta.ONLINE);
        venta.setEstado(EstadoVenta.PENDIENTE_PAGO);
        venta.setEstadoPago(EstadoPago.PENDIENTE);
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> comprobanteService.generar(10L, new GenerarComprobanteRequest(TipoComprobante.BOLETA, "op"), authAdmin()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("confirmadas");
    }

    @Test
    void noDuplicaComprobantePorVenta() {
        ComprobanteVenta existente = comprobante(EstadoComprobante.GENERADO);
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(ventaConfirmada(CanalVenta.ONLINE)));
        when(comprobanteRepository.findByVentaIdAndActivoTrue(10L)).thenReturn(Optional.of(existente));

        ComprobanteResponse response = comprobanteService.generar(10L, new GenerarComprobanteRequest(TipoComprobante.BOLETA, "op"), authAdmin());

        assertThat(response.id()).isEqualTo(55L);
        verify(serieRepository, never()).findByTipoComprobanteAndSerie(any(), any());
    }

    @Test
    void noDuplicaComprobantePorOperacionId() {
        ComprobanteVenta existente = comprobante(EstadoComprobante.GENERADO);
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(ventaConfirmada(CanalVenta.ONLINE)));
        when(comprobanteRepository.findByOperacionId("op")).thenReturn(Optional.of(existente));

        ComprobanteResponse response = comprobanteService.generar(10L, new GenerarComprobanteRequest(TipoComprobante.BOLETA, "op"), authAdmin());

        assertThat(response.id()).isEqualTo(55L);
        verify(comprobanteRepository, never()).findByVentaIdAndActivoTrue(any());
        verify(serieRepository, never()).findByTipoComprobanteAndSerie(any(), any());
    }

    @Test
    void correlativoIncrementaPorSerie() {
        Venta venta = ventaConfirmada(CanalVenta.ONLINE);
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));
        when(comprobanteRepository.findByVentaIdAndActivoTrue(10L)).thenReturn(Optional.empty());
        when(serieRepository.findByTipoComprobanteAndSerie(TipoComprobante.BOLETA, "B001"))
                .thenReturn(Optional.of(SerieComprobante.builder().id(1L).tipoComprobante(TipoComprobante.BOLETA).serie("B001").ultimoNumero(41L).build()));
        when(comprobanteRepository.save(any(ComprobanteVenta.class))).thenAnswer(invocation -> {
            ComprobanteVenta comprobante = invocation.getArgument(0);
            comprobante.setId(56L);
            return comprobante;
        });

        ComprobanteResponse response = comprobanteService.generar(10L, new GenerarComprobanteRequest(TipoComprobante.BOLETA, "op"), authAdmin());

        assertThat(response.numero()).isEqualTo("00000042");
    }

    @Test
    void anulaComprobante() {
        ComprobanteVenta comprobante = comprobante(EstadoComprobante.GENERADO);
        when(comprobanteRepository.findById(55L)).thenReturn(Optional.of(comprobante));
        when(comprobanteRepository.save(comprobante)).thenReturn(comprobante);

        ComprobanteResponse response = comprobanteService.anular(55L, new AnularComprobanteRequest("Venta anulada"), authVendedor(List.of(1L)));

        assertThat(response.estadoComprobante()).isEqualTo(EstadoComprobante.ANULADO);
        assertThat(response.motivoAnulacion()).isEqualTo("Venta anulada");
    }

    @Test
    void clientePuedeVerComprobantePropio() {
        when(comprobanteRepository.findById(55L)).thenReturn(Optional.of(comprobante(EstadoComprobante.GENERADO)));

        ComprobanteResponse response = comprobanteService.obtener(55L, authCliente(7L));

        assertThat(response.clienteId()).isEqualTo(7L);
    }

    @Test
    void clienteNoVeComprobanteAjeno() {
        when(comprobanteRepository.findById(55L)).thenReturn(Optional.of(comprobante(EstadoComprobante.GENERADO)));

        assertThatThrownBy(() -> comprobanteService.obtener(55L, authCliente(99L)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("cliente autenticado");
    }

    @Test
    void vendedorSoloTiendaPermitida() {
        when(comprobanteRepository.findById(55L)).thenReturn(Optional.of(comprobante(EstadoComprobante.GENERADO)));

        assertThatThrownBy(() -> comprobanteService.obtener(55L, authVendedor(List.of(2L))))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("alcance de tienda");
    }

    @Test
    void auditoriaCaidaNoRompeGeneracion() {
        Venta venta = ventaConfirmada(CanalVenta.FISICA);
        ComprobanteService serviceConAuditoriaReal = new ComprobanteService(
                comprobanteRepository,
                serieRepository,
                ventaRepository,
                external,
                new AuditoriaClientService(auditoriaClient),
                outbox
        );
        prepararGeneracion(venta, TipoComprobante.TICKET, "T001");
        doThrow(new RuntimeException("auditoria caida")).when(auditoriaClient).registrar(any(AuditoriaEventoRequest.class));

        ComprobanteResponse response = serviceConAuditoriaReal.generar(10L, new GenerarComprobanteRequest(TipoComprobante.TICKET, "op"), authAdmin());

        assertThat(response.id()).isEqualTo(55L);
    }

    private void prepararGeneracion(Venta venta, TipoComprobante tipo, String serie) {
        when(ventaRepository.findById(10L)).thenReturn(Optional.of(venta));
        when(comprobanteRepository.findByVentaIdAndActivoTrue(10L)).thenReturn(Optional.empty());
        when(serieRepository.findByTipoComprobanteAndSerie(tipo, serie))
                .thenReturn(Optional.of(SerieComprobante.builder().id(1L).tipoComprobante(tipo).serie(serie).ultimoNumero(0L).build()));
        when(external.obtenerCliente(7L)).thenReturn(new ClienteResumenResponse(7L, "DNI", "12345678", "Ana", "Perez", null, "ana@example.com", "999", true));
        when(external.obtenerProducto(101L)).thenReturn(new ProductoResumenResponse(101L, "Libro demo", "LIB-DEMO-001", new BigDecimal("100.00"), true, true, 1L));
        when(comprobanteRepository.save(any(ComprobanteVenta.class))).thenAnswer(invocation -> {
            ComprobanteVenta comprobante = invocation.getArgument(0);
            comprobante.setId(55L);
            return comprobante;
        });
    }

    private Venta ventaConfirmada(CanalVenta canal) {
        Venta venta = Venta.builder()
                .id(10L)
                .operacionId("venta-op")
                .clienteId(7L)
                .tiendaId(1L)
                .terminalId(canal == CanalVenta.FISICA ? 1L : null)
                .fechaVenta(LocalDateTime.now())
                .canalVenta(canal)
                .estado(EstadoVenta.CONFIRMADA)
                .estadoPago(EstadoPago.PAGADO)
                .metodoPago(MetodoPago.EFECTIVO)
                .subtotal(new BigDecimal("100.00"))
                .igv(new BigDecimal("18.00"))
                .total(new BigDecimal("118.00"))
                .build();
        venta.agregarItem(VentaItem.builder()
                .id(1L)
                .lineaId("L1")
                .productoId(101L)
                .nombreProductoSnapshot("Libro demo")
                .cantidad(1)
                .precioUnitario(new BigDecimal("100.00"))
                .subtotal(new BigDecimal("100.00"))
                .build());
        return venta;
    }

    private ComprobanteVenta comprobante(EstadoComprobante estado) {
        ComprobanteVenta comprobante = ComprobanteVenta.builder()
                .id(55L)
                .ventaId(10L)
                .clienteId(7L)
                .tiendaId(1L)
                .terminalId(1L)
                .tipoComprobante(TipoComprobante.TICKET)
                .estadoComprobante(estado)
                .serie("T001")
                .numero("00000001")
                .correlativo(1L)
                .moneda("PEN")
                .subtotal(new BigDecimal("100.00"))
                .igv(new BigDecimal("18.00"))
                .total(new BigDecimal("118.00"))
                .fechaEmision(LocalDateTime.now())
                .rucEmpresa("20600000001")
                .razonSocialEmpresa("LibWill Libreria y Papeleria SAC")
                .direccionEmpresa("Av. Demo 123, Lima")
                .hashInterno("abc")
                .operacionId("op")
                .activo(true)
                .build();
        comprobante.agregarDetalle(ComprobanteVentaDetalle.builder()
                .id(1L)
                .productoId(101L)
                .sku("LIB-DEMO-001")
                .nombreProducto("Libro demo")
                .cantidad(1)
                .precioUnitario(new BigDecimal("100.00"))
                .subtotal(new BigDecimal("84.75"))
                .igv(new BigDecimal("15.25"))
                .total(new BigDecimal("100.00"))
                .build());
        return comprobante;
    }

    private JwtAuthenticationToken authCliente(Long clienteId) { return auth("cliente", List.of("ROLE_CLIENTE"), 13L, clienteId, List.of()); }
    private JwtAuthenticationToken authAdmin() { return auth("admin", List.of("ROLE_ADMIN"), 10L, null, List.of()); }
    private JwtAuthenticationToken authVendedor(List<Long> tiendas) { return auth("vendedor", List.of("ROLE_VENDEDOR"), 11L, null, tiendas); }

    private JwtAuthenticationToken auth(String sub, List<String> roles, Long usuarioId, Long clienteId, List<Long> tiendaIds) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", sub);
        claims.put("roles", roles);
        claims.put("usuarioId", usuarioId);
        claims.put("tiendaIds", tiendaIds);
        if (clienteId != null) claims.put("clienteId", clienteId);
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").claims(values -> values.putAll(claims)).build();
        return new JwtAuthenticationToken(jwt, roles.stream().map(SimpleGrantedAuthority::new).toList(), sub);
    }
}
