package com.libwill.delivery.dto;
import com.libwill.delivery.entity.EstadoDelivery; import java.math.BigDecimal; import java.time.LocalDateTime;
public record EntregaRepartidorResponse(Long solicitudId,Long ventaId,Long tiendaId,EstadoDelivery estado,String direccionEntrega,String referenciaEntrega,BigDecimal distanciaKm,BigDecimal precioSugerido,BigDecimal montoOfrecido,LocalDateTime fechaExpiracion,LocalDateTime fechaAsignacion,LocalDateTime fechaEntrega) {}
