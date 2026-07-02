package com.libwill.catalogo.dto;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        Boolean activo
) {
}
