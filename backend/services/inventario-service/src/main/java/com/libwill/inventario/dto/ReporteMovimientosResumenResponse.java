package com.libwill.inventario.dto;

import java.util.List;

public record ReporteMovimientosResumenResponse(
        long totalMovimientos,
        int totalIngresos,
        int totalSalidas,
        int totalReservas,
        int totalLiberacionesReserva,
        int totalConfirmacionesReserva,
        int totalReposiciones,
        List<ReporteMovimientosPorTipoResponse> porTipo
) {}
