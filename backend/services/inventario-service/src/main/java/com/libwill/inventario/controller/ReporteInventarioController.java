package com.libwill.inventario.controller;

import com.libwill.inventario.dto.ReporteMovimientosResumenResponse;
import com.libwill.inventario.dto.ReporteStockBajoResponse;
import com.libwill.inventario.service.ReporteInventarioService;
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
@RequestMapping("/api/reportes/inventario")
public class ReporteInventarioController {
    private final ReporteInventarioService reporteInventarioService;

    @GetMapping("/stock-bajo")
    public List<ReporteStockBajoResponse> stockBajo(Authentication authentication) {
        return reporteInventarioService.stockBajo(authentication);
    }

    @GetMapping("/movimientos/resumen")
    public ReporteMovimientosResumenResponse resumenMovimientos(
            @RequestParam(required = false) Long tiendaId,
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            Authentication authentication) {
        return reporteInventarioService.resumenMovimientos(
                tiendaId,
                productoId,
                inicio(fechaDesde),
                fin(fechaHasta),
                authentication
        );
    }

    private LocalDateTime inicio(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate fecha) {
        return fecha == null ? null : fecha.atTime(LocalTime.MAX);
    }
}
