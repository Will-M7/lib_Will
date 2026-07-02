package com.libwill.ventas.dto;

import com.libwill.ventas.entity.CanalVenta;
import java.math.BigDecimal;

public record ReporteVentasPorCanalResponse(
        CanalVenta canalVenta,
        long totalVentas,
        BigDecimal totalMonto
) {}
