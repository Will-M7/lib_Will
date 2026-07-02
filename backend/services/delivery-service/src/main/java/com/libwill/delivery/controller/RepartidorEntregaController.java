package com.libwill.delivery.controller;
import com.libwill.delivery.dto.*; import com.libwill.delivery.entity.EstadoDelivery; import com.libwill.delivery.service.RepartidorEntregaService; import jakarta.validation.Valid; import java.util.List; import lombok.RequiredArgsConstructor; import org.springframework.http.ResponseEntity; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequiredArgsConstructor @RequestMapping("/api/delivery") public class RepartidorEntregaController {private final RepartidorEntregaService service;
@GetMapping("/repartidor/solicitudes-disponibles") public List<SolicitudDisponibleResponse> disponibles(Authentication a){return service.disponibles(a);}
@PostMapping("/solicitudes/{id}/aceptar") public EntregaRepartidorResponse aceptar(@PathVariable Long id,Authentication a){return service.aceptar(id,a);}
@GetMapping("/repartidor/entrega-activa") public ResponseEntity<EntregaRepartidorResponse> activa(Authentication a){var r=service.activa(a);return r==null?ResponseEntity.noContent().build():ResponseEntity.ok(r);}
@GetMapping("/repartidor/mis-entregas") public List<EntregaRepartidorResponse> mias(Authentication a){return service.mias(a);}
@PatchMapping("/solicitudes/{id}/en-tienda") public EntregaRepartidorResponse enTienda(@PathVariable Long id,Authentication a){return service.cambiarEstado(id,EstadoDelivery.REPARTIDOR_EN_TIENDA,null,a);}
@PatchMapping("/solicitudes/{id}/recogido") public EntregaRepartidorResponse recogido(@PathVariable Long id,Authentication a){return service.cambiarEstado(id,EstadoDelivery.RECOGIDO,null,a);}
@PatchMapping("/solicitudes/{id}/en-camino") public EntregaRepartidorResponse enCamino(@PathVariable Long id,Authentication a){return service.cambiarEstado(id,EstadoDelivery.EN_CAMINO,null,a);}
@PatchMapping("/solicitudes/{id}/entregado") public EntregaRepartidorResponse entregado(@PathVariable Long id,Authentication a){return service.cambiarEstado(id,EstadoDelivery.ENTREGADO,null,a);}
@PatchMapping("/solicitudes/{id}/fallido") public EntregaRepartidorResponse fallido(@PathVariable Long id,@Valid @RequestBody(required=false) FallarDeliveryRequest r,Authentication a){return service.cambiarEstado(id,EstadoDelivery.FALLIDO,r==null?null:r.motivo(),a);}
@PostMapping("/repartidor/ubicacion") public RepartidorResponse ubicacion(@Valid @RequestBody UbicacionRequest r,Authentication a){return service.ubicacion(r,a);}
@GetMapping("/ventas/{ventaId}/seguimiento") public SeguimientoDeliveryResponse seguimiento(@PathVariable Long ventaId,Authentication a){return service.seguimiento(ventaId,a);}}
