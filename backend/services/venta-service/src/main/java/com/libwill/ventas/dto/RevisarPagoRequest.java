package com.libwill.ventas.dto;

import jakarta.validation.constraints.Size;

public record RevisarPagoRequest(
        @Size(max = 500) String observacionRevision
) {}
