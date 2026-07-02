package com.libwill.ventas.dto;

public record ReservaStockRequest(String operacionId, String lineaId, Long productoId, Long tiendaId, Integer cantidad, String motivo, String referencia) {}
