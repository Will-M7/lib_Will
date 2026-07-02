package com.libwill.tienda.dto;

import com.libwill.tienda.entity.EstadoTienda;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record TiendaRequest(
        @NotBlank String codigo,
        @NotBlank String nombre,
        String direccion,
        String ubigeo,
        String departamento,
        String provincia,
        String distrito,
        BigDecimal latitud,
        BigDecimal longitud,
        String telefono,
        String correo,
        EstadoTienda estado,
        Boolean atiendeOnline,
        Boolean permiteVentaOffline
) {
}
