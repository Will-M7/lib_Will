package com.libwill.auth.dto;

import com.libwill.auth.entity.TipoDocumento;
import java.time.LocalDateTime;

public record ClienteResponse(
        Long id,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String razonSocial,
        String email,
        String telefono,
        String direccion,
        Boolean activo,
        String nombreComercial,
        String correo,
        Long usuarioId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
