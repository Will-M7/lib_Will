package com.libwill.tienda.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ZonaCoberturaRequest(
        @NotBlank String departamento,
        @NotBlank String provincia,
        @NotBlank String distrito,
        @NotNull @DecimalMin("0.00") BigDecimal costoEnvio,
        @NotNull @Positive Integer tiempoEstimadoMin,
        Boolean activo
) {
}
