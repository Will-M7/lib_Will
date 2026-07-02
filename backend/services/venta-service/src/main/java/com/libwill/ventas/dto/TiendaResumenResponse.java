package com.libwill.ventas.dto;

public record TiendaResumenResponse(
        Long id,
        String codigo,
        String nombre,
        String estado,
        Boolean atiendeOnline,
        Boolean permiteVentaOffline
) {
}
