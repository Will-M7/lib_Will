package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ReportePagosResumenResponse(
        long pagosPendientes,
        long pagosEnRevision,
        long pagosAprobados,
        long pagosRechazados,
        BigDecimal montoAprobado
) {}
