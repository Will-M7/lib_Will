package com.libwill.ventas.dto;

public record ReposicionStockRequest(
        String operacionId,
        String operacionOrigenId,
        String lineaId,
        Long productoId,
        Long tiendaId,
        Integer cantidad,
        String motivo,
        String referencia
) {}
