package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ReporteVentasPorTiendaResponse(
        Long tiendaId,
        long totalVentas,
        BigDecimal totalMonto
) {}
