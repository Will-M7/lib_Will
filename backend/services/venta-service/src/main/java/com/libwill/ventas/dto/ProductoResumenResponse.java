package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ProductoResumenResponse(
        Long id,
        String nombre,
        String sku,
        BigDecimal precioMinorista,
        Boolean activo,
        Boolean visibleWeb,
        Long categoriaId
) {
}
