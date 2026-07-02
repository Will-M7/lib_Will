package com.libwill.delivery.dto;
import java.math.BigDecimal; import java.time.LocalDateTime;
public record SolicitudDisponibleResponse(Long solicitudId,Long ventaId,Long tiendaId,String nombreTienda,String direccionEntrega,String referenciaEntrega,BigDecimal distanciaKm,BigDecimal precioSugerido,BigDecimal montoOfrecido,LocalDateTime fechaExpiracion) {}
