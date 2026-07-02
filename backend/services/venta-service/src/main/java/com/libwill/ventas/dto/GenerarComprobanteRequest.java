package com.libwill.ventas.dto;

import com.libwill.ventas.entity.TipoComprobante;
import jakarta.validation.constraints.Size;

public record GenerarComprobanteRequest(
        TipoComprobante tipoComprobante,
        @Size(max = 36) String operacionId
) {}
