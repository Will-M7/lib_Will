package com.libwill.ventas.dto;

import java.math.BigDecimal;

public record ComprobanteDetalleResponse(
        Long id,
        Long productoId,
        String sku,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total
) {}
