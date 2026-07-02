package com.libwill.ventas.dto;

import java.time.LocalDateTime;

public record EstadoOperativoVentaResponse(
        long compensacionesPendientes,
        long compensacionesResueltas,
        long ventasFallidas,
        long ventasEnCompensacionPendiente,
        long reservasExpiradas,
        long circuitBreakersAbiertos,
        LocalDateTime timestamp
) {}
