package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.ventas.dto.ReporteComprobantesResumenResponse;
import com.libwill.ventas.dto.ReportePagosResumenResponse;
import com.libwill.ventas.dto.ReporteVentasResumenResponse;
import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.entity.ComprobanteVenta;
import com.libwill.ventas.entity.EstadoComprobante;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.entity.MetodoPago;
import com.libwill.ventas.entity.PagoVenta;
import com.libwill.ventas.entity.TipoComprobante;
import com.libwill.ventas.entity.Venta;
import com.libwill.ventas.repository.ComprobanteVentaRepository;
import com.libwill.ventas.repository.PagoVentaRepository;
import com.libwill.ventas.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
class ReporteVentaServiceTest {
    @Mock VentaRepository ventaRepository;
    @Mock PagoVentaRepository pagoRepository;
    @Mock ComprobanteVentaRepository comprobanteRepository;
    @Mock AuditoriaClientService auditoria;

    private ReporteVentaService service;

    @BeforeEach
    void setUp() {
        service = new ReporteVentaService(ventaRepository, pagoRepository, comprobanteRepository, auditoria);
    }

    @Test
    void resumeVentasConFiltrosBasicos() {
        when(ventaRepository.buscarParaReporte(any(), any(), any(), any())).thenReturn(List.of(
                venta(CanalVenta.FISICA, EstadoVenta.CONFIRMADA, "118.00", 1L),
                venta(CanalVenta.ONLINE, EstadoVenta.PENDIENTE_PAGO, "59.00", 1L),
                venta(CanalVenta.ONLINE, EstadoVenta.ANULADA, "20.00", 1L)
        ));

        ReporteVentasResumenResponse response = service.resumenVentas(null, null, 1L, null, auth("admin", List.of("ROLE_ADMIN"), null));

        assertThat(response.totalVentas()).isEqualTo(3);
        assertThat(response.totalMonto()).isEqualByComparingTo("197.00");
        assertThat(response.ventasFisicas()).isEqualTo(1);
        assertThat(response.ventasOnline()).isEqualTo(2);
        assertThat(response.ventasConfirmadas()).isEqualTo(1);
        assertThat(response.ventasPendientesPago()).isEqualTo(1);
        assertThat(response.ventasAnuladas()).isEqualTo(1);
        verify(auditoria).registrar(any());
    }

    @Test
    void resumePagosPorAlcanceDeTienda() {
        when(pagoRepository.findAll()).thenReturn(List.of(
                pago(EstadoPago.PENDIENTE, "118.00", 1L),
                pago(EstadoPago.EN_REVISION, "50.00", 1L),
                pago(EstadoPago.APROBADO, "80.00", 1L),
                pago(EstadoPago.RECHAZADO, "10.00", 2L)
        ));

        ReportePagosResumenResponse response = service.resumenPagos(auth("vendedor", List.of("ROLE_VENDEDOR"), List.of(1L)));

        assertThat(response.pagosPendientes()).isEqualTo(1);
        assertThat(response.pagosEnRevision()).isEqualTo(1);
        assertThat(response.pagosAprobados()).isEqualTo(1);
        assertThat(response.pagosRechazados()).isZero();
        assertThat(response.montoAprobado()).isEqualByComparingTo("80.00");
    }

    @Test
    void resumeComprobantes() {
        when(comprobanteRepository.findAll()).thenReturn(List.of(
                comprobante(TipoComprobante.TICKET, EstadoComprobante.GENERADO, "20.00", 1L),
                comprobante(TipoComprobante.BOLETA, EstadoComprobante.GENERADO, "30.00", 1L),
                comprobante(TipoComprobante.FACTURA, EstadoComprobante.ANULADO, "40.00", 1L)
        ));

        ReporteComprobantesResumenResponse response = service.resumenComprobantes(auth("admin", List.of("ROLE_ADMIN"), null));

        assertThat(response.comprobantesGenerados()).isEqualTo(2);
        assertThat(response.comprobantesAnulados()).isEqualTo(1);
        assertThat(response.tickets()).isEqualTo(1);
        assertThat(response.boletas()).isEqualTo(1);
        assertThat(response.facturas()).isEqualTo(1);
        assertThat(response.montoTotal()).isEqualByComparingTo("50.00");
    }

    @Test
    void clienteNoConsultaReportesAdministrativos() {
        assertThatThrownBy(() -> service.resumenVentas(null, null, null, null, auth("cliente", List.of("ROLE_CLIENTE"), null)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("reportes administrativos");
    }

    private Venta venta(CanalVenta canal, EstadoVenta estado, String total, Long tiendaId) {
        return Venta.builder()
                .id(1L)
                .operacionId("op")
                .tiendaId(tiendaId)
                .fechaVenta(LocalDateTime.now())
                .canalVenta(canal)
                .estadoPago(estado == EstadoVenta.CONFIRMADA ? EstadoPago.PAGADO : EstadoPago.PENDIENTE)
                .subtotal(BigDecimal.TEN)
                .igv(BigDecimal.ONE)
                .total(new BigDecimal(total))
                .metodoPago(MetodoPago.EFECTIVO)
                .estado(estado)
                .build();
    }

    private PagoVenta pago(EstadoPago estado, String monto, Long tiendaId) {
        return PagoVenta.builder()
                .id(1L)
                .ventaId(10L)
                .clienteId(7L)
                .tiendaId(tiendaId)
                .metodoPago(MetodoPago.YAPE)
                .estadoPago(estado)
                .monto(new BigDecimal(monto))
                .moneda("PEN")
                .fechaRegistro(LocalDateTime.now())
                .operacionId("op-pago")
                .activo(true)
                .build();
    }

    private ComprobanteVenta comprobante(TipoComprobante tipo, EstadoComprobante estado, String total, Long tiendaId) {
        return ComprobanteVenta.builder()
                .id(1L)
                .ventaId(10L)
                .tiendaId(tiendaId)
                .tipoComprobante(tipo)
                .estadoComprobante(estado)
                .serie("T001")
                .numero("00000001")
                .correlativo(1L)
                .moneda("PEN")
                .subtotal(BigDecimal.TEN)
                .igv(BigDecimal.ONE)
                .total(new BigDecimal(total))
                .fechaEmision(LocalDateTime.now())
                .rucEmpresa("20600000001")
                .razonSocialEmpresa("LibWill")
                .direccionEmpresa("Lima")
                .hashInterno("hash")
                .operacionId("op")
                .activo(true)
                .build();
    }

    private JwtAuthenticationToken auth(String sub, List<String> roles, List<Long> tiendaIds) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", sub);
        claims.put("roles", roles);
        claims.put("usuarioId", 10L);
        claims.put("tiendaIds", tiendaIds == null ? List.of() : tiendaIds);
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").claims(values -> values.putAll(claims)).build();
        return new JwtAuthenticationToken(jwt, roles.stream().map(SimpleGrantedAuthority::new).toList(), sub);
    }
}
