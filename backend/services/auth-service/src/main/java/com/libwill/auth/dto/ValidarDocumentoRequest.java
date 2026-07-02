package com.libwill.auth.dto;

import com.libwill.auth.entity.TipoDocumento;
import jakarta.validation.constraints.NotNull;

public record ValidarDocumentoRequest(
        @NotNull(message = "El tipoDocumento es obligatorio")
        TipoDocumento tipoDocumento,
        String numeroDocumento
) {
}
