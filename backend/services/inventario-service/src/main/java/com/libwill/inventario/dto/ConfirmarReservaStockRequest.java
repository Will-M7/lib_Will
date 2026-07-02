package com.libwill.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConfirmarReservaStockRequest(
        @NotBlank(message = "El operacionId es obligatorio")
        @Size(max = 36, message = "El operacionId no debe superar 36 caracteres")
        String operacionId,

        @NotBlank(message = "El operacionOrigenId es obligatorio")
        @Size(max = 36, message = "El operacionOrigenId no debe superar 36 caracteres")
        String operacionOrigenId,

        @NotBlank(message = "El lineaId es obligatorio")
        @Size(max = 50, message = "El lineaId no debe superar 50 caracteres")
        String lineaId,

        @NotNull(message = "El productoId es obligatorio")
        Long productoId,

        @NotNull(message = "El tiendaId es obligatorio")
        Long tiendaId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        Integer cantidad,

        @Size(max = 300, message = "El motivo no debe superar 300 caracteres")
        String motivo,

        @Size(max = 100, message = "La referencia no debe superar 100 caracteres")
        String referencia
) {
}
