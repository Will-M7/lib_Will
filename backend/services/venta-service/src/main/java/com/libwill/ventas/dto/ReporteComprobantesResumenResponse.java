package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ReporteComprobantesResumenResponse(
        long comprobantesGenerados,
        long comprobantesAnulados,
        long tickets,
        long boletas,
        long facturas,
        BigDecimal montoTotal
) {}
