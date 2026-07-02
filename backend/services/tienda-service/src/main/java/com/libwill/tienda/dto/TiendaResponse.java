package com.libwill.tienda.dto;

import com.libwill.tienda.entity.EstadoTienda;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TiendaResponse(
        Long id,
        String codigo,
        String nombre,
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
        Boolean permiteVentaOffline,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
