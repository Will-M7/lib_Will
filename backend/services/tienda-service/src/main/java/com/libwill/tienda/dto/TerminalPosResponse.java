package com.libwill.tienda.dto;

import java.time.LocalDateTime;

public record TerminalPosResponse(
        Long id,
        Long tiendaId,
        String codigo,
        String nombre,
        Boolean activo,
        LocalDateTime ultimoSync,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
