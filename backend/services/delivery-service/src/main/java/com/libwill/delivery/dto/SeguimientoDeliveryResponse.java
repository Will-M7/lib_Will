package com.libwill.delivery.dto;
import com.libwill.delivery.entity.*; import java.math.BigDecimal; import java.time.LocalDateTime;
public record SeguimientoDeliveryResponse(EstadoDelivery estadoDelivery,Long ventaId,Long solicitudId,RepartidorSeguimiento repartidorAsignado,UbicacionSeguimiento ubicacionActual,BigDecimal montoOfrecido,BigDecimal distanciaKm,LocalDateTime fechaExpiracion,LocalDateTime fechaAsignacion,LocalDateTime fechaEntrega) {
 public record RepartidorSeguimiento(String nombres,TipoVehiculo tipoVehiculo,String placa) {}
 public record UbicacionSeguimiento(BigDecimal latitud,BigDecimal longitud,LocalDateTime ultimaActualizacion) {}
}
