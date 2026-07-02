package com.libwill.ventas.dto;

import java.time.LocalDateTime;

public record TerminalPosResumenResponse(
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
