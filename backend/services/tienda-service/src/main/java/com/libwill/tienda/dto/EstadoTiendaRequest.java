package com.libwill.tienda.dto;

import com.libwill.tienda.entity.EstadoTienda;
import jakarta.validation.constraints.NotNull;

public record EstadoTiendaRequest(
        @NotNull EstadoTienda estado,
        Boolean atiendeOnline
) {
}
