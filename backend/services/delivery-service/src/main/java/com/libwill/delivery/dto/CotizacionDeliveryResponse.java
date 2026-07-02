package com.libwill.delivery.dto; import java.math.BigDecimal; public record CotizacionDeliveryResponse(Long ventaId,Long tiendaId,BigDecimal distanciaKm,BigDecimal precioSugerido) {}
