package com.libwill.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IngresoStockRequest(
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        Integer cantidad,

        @Size(max = 300, message = "El motivo no debe superar 300 caracteres")
        String motivo,

        @Size(max = 100, message = "La referencia no debe superar 100 caracteres")
        String referencia,

        @Min(value = 0, message = "El stockMinimo debe ser mayor o igual a 0")
        Integer stockMinimo
) {
}
