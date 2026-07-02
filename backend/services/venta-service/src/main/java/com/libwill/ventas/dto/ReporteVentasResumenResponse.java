package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ReporteVentasResumenResponse(
        long totalVentas,
        BigDecimal totalMonto,
        long ventasFisicas,
        long ventasOnline,
        long ventasConfirmadas,
        long ventasPendientesPago,
        long ventasAnuladas,
        long ventasExpiradas
) {}
