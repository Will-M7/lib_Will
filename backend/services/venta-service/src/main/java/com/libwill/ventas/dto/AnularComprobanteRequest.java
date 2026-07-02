package com.libwill.ventas.dto;

import jakarta.validation.constraints.Size;

public record AnularComprobanteRequest(
        @Size(max = 300) String motivoAnulacion
) {}
