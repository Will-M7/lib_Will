package com.libwill.catalogo.dto;

import java.math.BigDecimal;

public record ProductoPublicoResponse(Long id, String nombre, String imagenUrl,
        BigDecimal precioMinorista, String descripcionCorta,
        CategoriaPublicaResponse categoria, Boolean disponible, Boolean visibleWeb) {
    public record CategoriaPublicaResponse(Long id, String nombre) {}
}
