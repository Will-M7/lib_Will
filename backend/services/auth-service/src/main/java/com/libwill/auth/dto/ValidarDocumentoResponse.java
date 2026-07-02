package com.libwill.auth.dto;

import com.libwill.auth.entity.TipoDocumento;

public record ValidarDocumentoResponse(
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        boolean valido,
        String mensaje
) {
}
