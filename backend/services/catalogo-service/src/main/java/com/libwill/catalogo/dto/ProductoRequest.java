package com.libwill.catalogo.dto;

import com.libwill.catalogo.entity.TipoProducto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Size(max = 180) String nombre,
        @Size(max = 1000) String descripcion,
        @NotBlank @Size(max = 60) String sku,
        @Size(max = 60) String codigoBarras,
        @Size(max = 100) String presentacion,
        @NotNull Long categoriaId,
        @NotNull @DecimalMin("0.00") BigDecimal precioMinorista,
        @DecimalMin("0.00") BigDecimal precioMayorista,
        @NotNull @DecimalMin("0.00") BigDecimal precioCosto,
        @DecimalMin("0.00") BigDecimal precioSinIgv,
        @DecimalMin("0.00") BigDecimal precioMayoristaSinIgv,
        @NotBlank @Size(max = 10) String unidadMedidaSunat,
        @NotBlank @Size(max = 10) String tipoAfectacionIgv,
        @Size(max = 500) String imagenUrl,
        @NotNull TipoProducto tipoProducto,
        @Size(max = 150) String autor,
        @Size(max = 150) String editorial,
        @Size(max = 30) String isbn,
        Boolean visibleWeb,
        Boolean activo
) {
}
