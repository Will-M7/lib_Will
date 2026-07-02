package com.libwill.ventas.service;

import com.libwill.ventas.dto.AuditoriaEventoRequest;
import com.libwill.ventas.dto.ReporteComprobantesResumenResponse;
import com.libwill.ventas.dto.ReportePagosResumenResponse;
import com.libwill.ventas.dto.ReporteVentasPorCanalResponse;
import com.libwill.ventas.dto.ReporteVentasPorTiendaResponse;
import com.libwill.ventas.dto.ReporteVentasResumenResponse;
import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.entity.ComprobanteVenta;
import com.libwill.ventas.entity.EstadoComprobante;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.entity.PagoVenta;
import com.libwill.ventas.entity.TipoComprobante;
import com.libwill.ventas.entity.Venta;
import com.libwill.ventas.repository.ComprobanteVentaRepository;
import com.libwill.ventas.repository.PagoVentaRepository;
import com.libwill.ventas.repository.VentaRepository;
import com.libwill.ventas.security.UsuarioAutenticado;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReporteVentaService {
    private final VentaRepository ventaRepository;
    private final PagoVentaRepository pagoRepository;
    private final ComprobanteVentaRepository comprobanteRepository;
    private final AuditoriaClientService auditoria;

    public ReporteVentasResumenResponse resumenVentas(LocalDateTime desde, LocalDateTime hasta, Long tiendaId,
                                                       CanalVenta canalVenta, Authentication authentication) {
        List<Venta> ventas = ventasFiltradas(desde, hasta, tiendaId, canalVenta, authentication);
        auditar(authentication, "VENTAS_RESUMEN", tiendaId);
        return new ReporteVentasResumenResponse(
                ventas.size(),
                sumarVentas(ventas),
                contar(ventas, venta -> venta.getCanalVenta() == CanalVenta.FISICA),
                contar(ventas, venta -> venta.getCanalVenta() == CanalVenta.ONLINE),
                contar(ventas, venta -> venta.getEstado() == EstadoVenta.CONFIRMADA),
                contar(ventas, venta -> venta.getEstado() == EstadoVenta.PENDIENTE_PAGO),
                contar(ventas, venta -> venta.getEstado() == EstadoVenta.ANULADA),
                contar(ventas, venta -> venta.getEstado() == EstadoVenta.EXPIRADA)
        );
    }

    public List<ReporteVentasPorTiendaResponse> ventasPorTienda(LocalDateTime desde, LocalDateTime hasta,
                                                                CanalVenta canalVenta, Authentication authentication) {
        List<Venta> ventas = ventasFiltradas(desde, hasta, null, canalVenta, authentication);
        auditar(authentication, "VENTAS_POR_TIENDA", null);
        return ventas.stream()
                .collect(Collectors.groupingBy(Venta::getTiendaId))
                .entrySet().stream()
                .map(entry -> new ReporteVentasPorTiendaResponse(entry.getKey(), entry.getValue().size(), sumarVentas(entry.getValue())))
                .sorted(Comparator.comparing(ReporteVentasPorTiendaResponse::tiendaId))
                .toList();
    }

    public List<ReporteVentasPorCanalResponse> ventasPorCanal(LocalDateTime desde, LocalDateTime hasta,
                                                              Long tiendaId, Authentication authentication) {
        List<Venta> ventas = ventasFiltradas(desde, hasta, tiendaId, null, authentication);
        auditar(authentication, "VENTAS_POR_CANAL", tiendaId);
        return ventas.stream()
                .collect(Collectors.groupingBy(Venta::getCanalVenta))
                .entrySet().stream()
                .map(entry -> new ReporteVentasPorCanalResponse(entry.getKey(), entry.getValue().size(), sumarVentas(entry.getValue())))
                .sorted(Comparator.comparing(response -> response.canalVenta().name()))
                .toList();
    }

    public ReportePagosResumenResponse resumenPagos(Authentication authentication) {
        UsuarioAutenticado usuario = validarAdministrativo(authentication);
        List<PagoVenta> pagos = pagoRepository.findAll().stream()
                .filter(PagoVenta::getActivo)
                .filter(pago -> usuario.admin() || usuario.tieneTienda(pago.getTiendaId()))
                .toList();
        auditar(authentication, "PAGOS_RESUMEN", null);
        return new ReportePagosResumenResponse(
                contar(pagos, pago -> pago.getEstadoPago() == EstadoPago.PENDIENTE),
                contar(pagos, pago -> pago.getEstadoPago() == EstadoPago.EN_REVISION),
                contar(pagos, pago -> pago.getEstadoPago() == EstadoPago.APROBADO),
                contar(pagos, pago -> pago.getEstadoPago() == EstadoPago.RECHAZADO),
                pagos.stream()
                        .filter(pago -> pago.getEstadoPago() == EstadoPago.APROBADO)
                        .map(PagoVenta::getMonto)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

    public ReporteComprobantesResumenResponse resumenComprobantes(Authentication authentication) {
        UsuarioAutenticado usuario = validarAdministrativo(authentication);
        List<ComprobanteVenta> comprobantes = comprobanteRepository.findAll().stream()
                .filter(comprobante -> usuario.admin() || usuario.tieneTienda(comprobante.getTiendaId()))
                .toList();
        auditar(authentication, "COMPROBANTES_RESUMEN", null);
        return new ReporteComprobantesResumenResponse(
                contar(comprobantes, comprobante -> comprobante.getEstadoComprobante() == EstadoComprobante.GENERADO),
                contar(comprobantes, comprobante -> comprobante.getEstadoComprobante() == EstadoComprobante.ANULADO),
                contar(comprobantes, comprobante -> comprobante.getTipoComprobante() == TipoComprobante.TICKET),
                contar(comprobantes, comprobante -> comprobante.getTipoComprobante() == TipoComprobante.BOLETA),
                contar(comprobantes, comprobante -> comprobante.getTipoComprobante() == TipoComprobante.FACTURA),
                comprobantes.stream()
                        .filter(comprobante -> comprobante.getEstadoComprobante() == EstadoComprobante.GENERADO)
                        .map(ComprobanteVenta::getTotal)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
    }

    private List<Venta> ventasFiltradas(LocalDateTime desde, LocalDateTime hasta, Long tiendaId,
                                        CanalVenta canalVenta, Authentication authentication) {
        UsuarioAutenticado usuario = validarAdministrativo(authentication);
        if (tiendaId != null && !usuario.admin() && !usuario.tieneTienda(tiendaId)) {
            throw new AccessDeniedException("El usuario no tiene alcance de tienda para consultar reportes");
        }
        return ventaRepository.buscarParaReporte(desde, hasta, tiendaId, canalVenta).stream()
                .filter(venta -> usuario.admin() || usuario.tieneTienda(venta.getTiendaId()))
                .toList();
    }

    private UsuarioAutenticado validarAdministrativo(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda() && !usuario.vendedor()) {
            throw new AccessDeniedException("El usuario no tiene permisos para consultar reportes administrativos");
        }
        if (!usuario.admin() && usuario.tiendaIds().isEmpty()) {
            throw new AccessDeniedException("El usuario no tiene tiendas asignadas para consultar reportes");
        }
        return usuario;
    }

    private BigDecimal sumarVentas(List<Venta> ventas) {
        return ventas.stream()
                .map(Venta::getTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private <T> long contar(List<T> items, Predicate<T> predicate) {
        return items.stream().filter(predicate).count();
    }

    private void auditar(Authentication authentication, String reporte, Long tiendaId) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        Map<String, Object> detalle = Map.of("reporte", reporte);
        auditoria.registrar(new AuditoriaEventoRequest(
                "venta-service",
                "REPORTE_CONSULTADO",
                "REPORTE",
                reporte,
                usuario.usuarioId(),
                authentication != null ? authentication.getName() : null,
                authentication != null ? authentication.getAuthorities().toString() : null,
                tiendaId,
                null,
                usuario.clienteId(),
                null,
                "ADMIN",
                null,
                null,
                null,
                "OK",
                detalle.toString(),
                null
        ));
    }
}
