package com.libwill.inventario.dto;

import com.libwill.inventario.entity.TipoMovimiento;

public record ReporteMovimientosPorTipoResponse(
        TipoMovimiento tipoMovimiento,
        long totalMovimientos,
        int cantidadTotal
) {}
