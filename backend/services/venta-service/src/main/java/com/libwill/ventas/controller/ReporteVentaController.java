package com.libwill.ventas.controller;

import com.libwill.ventas.dto.ReporteComprobantesResumenResponse;
import com.libwill.ventas.dto.ReportePagosResumenResponse;
import com.libwill.ventas.dto.ReporteVentasPorCanalResponse;
import com.libwill.ventas.dto.ReporteVentasPorTiendaResponse;
import com.libwill.ventas.dto.ReporteVentasResumenResponse;
import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.service.ReporteVentaService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reportes")
public class ReporteVentaController {
    private final ReporteVentaService reporteVentaService;

    @GetMapping("/ventas/resumen")
    public ReporteVentasResumenResponse resumenVentas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) Long tiendaId,
            @RequestParam(required = false) CanalVenta canalVenta,
            Authentication authentication) {
        return reporteVentaService.resumenVentas(inicio(fechaDesde), fin(fechaHasta), tiendaId, canalVenta, authentication);
    }

    @GetMapping("/ventas/por-tienda")
    public List<ReporteVentasPorTiendaResponse> ventasPorTienda(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) CanalVenta canalVenta,
            Authentication authentication) {
        return reporteVentaService.ventasPorTienda(inicio(fechaDesde), fin(fechaHasta), canalVenta, authentication);
    }

    @GetMapping("/ventas/por-canal")
    public List<ReporteVentasPorCanalResponse> ventasPorCanal(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) Long tiendaId,
            Authentication authentication) {
        return reporteVentaService.ventasPorCanal(inicio(fechaDesde), fin(fechaHasta), tiendaId, authentication);
    }

    @GetMapping("/pagos/resumen")
    public ReportePagosResumenResponse resumenPagos(Authentication authentication) {
        return reporteVentaService.resumenPagos(authentication);
    }

    @GetMapping("/comprobantes/resumen")
    public ReporteComprobantesResumenResponse resumenComprobantes(Authentication authentication) {
        return reporteVentaService.resumenComprobantes(authentication);
    }

    private LocalDateTime inicio(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate fecha) {
        return fecha == null ? null : fecha.atTime(LocalTime.MAX);
    }
}
