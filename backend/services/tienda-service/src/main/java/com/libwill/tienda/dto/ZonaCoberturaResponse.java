package com.libwill.tienda.dto;

import java.math.BigDecimal;

public record ZonaCoberturaResponse(
        Long id,
        Long tiendaId,
        String departamento,
        String provincia,
        String distrito,
        BigDecimal costoEnvio,
        Integer tiempoEstimadoMin,
        Boolean activo
) {
}
