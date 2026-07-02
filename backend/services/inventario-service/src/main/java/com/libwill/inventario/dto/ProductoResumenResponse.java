package com.libwill.inventario.dto;

import java.math.BigDecimal;

public record ProductoResumenResponse(
        Long id,
        String nombre,
        String sku,
        BigDecimal precioMinorista,
        Boolean activo,
        Long categoriaId
) {
}
