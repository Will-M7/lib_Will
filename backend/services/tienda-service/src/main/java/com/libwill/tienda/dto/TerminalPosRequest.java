package com.libwill.tienda.dto;

import jakarta.validation.constraints.NotBlank;

public record TerminalPosRequest(
        @NotBlank String codigo,
        String nombre,
        Boolean activo
) {
}
