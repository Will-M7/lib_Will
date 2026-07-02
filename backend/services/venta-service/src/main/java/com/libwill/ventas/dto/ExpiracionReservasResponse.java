package com.libwill.ventas.dto;

public record ExpiracionReservasResponse(
        int ventasProcesadas,
        int ventasExpiradas,
        int ventasConError
) {
}
