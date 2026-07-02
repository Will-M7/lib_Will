package com.libwill.catalogo.dto;

import com.libwill.catalogo.entity.TipoProducto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        String sku,
        String codigoBarras,
        String presentacion,
        CategoriaResponse categoria,
        Long categoriaId,
        BigDecimal precioMinorista,
        BigDecimal precioMayorista,
        BigDecimal precioCosto,
        BigDecimal precioSinIgv,
        BigDecimal precioMayoristaSinIgv,
        String unidadMedidaSunat,
        String tipoAfectacionIgv,
        String imagenUrl,
        TipoProducto tipoProducto,
        String autor,
        String editorial,
        String isbn,
        Boolean visibleWeb,
        Boolean activo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String createdBy,
        String updatedBy
) {
}
