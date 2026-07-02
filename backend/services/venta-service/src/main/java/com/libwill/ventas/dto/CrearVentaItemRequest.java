package com.libwill.ventas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearVentaItemRequest(
        @Size(max = 50, message = "El lineaId no debe superar 50 caracteres") String lineaId,
        @NotNull(message = "El productoId es obligatorio") Long productoId,
        @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad debe ser mayor a 0") Integer cantidad
) {
    public CrearVentaItemRequest(Long productoId, Integer cantidad) {
        this(null, productoId, cantidad);
    }
}
