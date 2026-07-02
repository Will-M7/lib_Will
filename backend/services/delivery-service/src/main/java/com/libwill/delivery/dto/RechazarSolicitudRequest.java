package com.libwill.delivery.dto; import jakarta.validation.constraints.*; public record RechazarSolicitudRequest(@NotBlank @Size(max=500) String motivo) {}
