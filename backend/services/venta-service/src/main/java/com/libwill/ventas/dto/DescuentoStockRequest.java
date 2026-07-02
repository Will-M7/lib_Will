package com.libwill.ventas.dto;

public record DescuentoStockRequest(String operacionId, String lineaId, Long productoId, Long tiendaId, Integer cantidad, String motivo, String referencia) {}
