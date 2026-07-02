package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record VentaItemResponse(Long id, String lineaId, Long productoId, String nombreProductoSnapshot, Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}
