package com.libwill.ventas.controller;

import com.libwill.ventas.dto.*;
import com.libwill.ventas.service.VentaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ventas")
public class VentaController {
    private final VentaService ventaService;

    @PostMapping("/online/rapida") public ResponseEntity<VentaResponse> rapida(@Valid @RequestBody CrearVentaRapidaRequest request){ var response=ventaService.crearRapida(request); return ResponseEntity.created(URI.create("/api/ventas/online/rapida/"+response.codigoSeguimiento())).body(response); }
    @GetMapping("/online/rapida/{codigoSeguimiento}") public VentaResponse seguimiento(@PathVariable String codigoSeguimiento){return ventaService.consultarRapida(codigoSeguimiento);}

    @PostMapping
    public ResponseEntity<VentaResponse> crear(@Valid @RequestBody CrearVentaRequest request, Authentication authentication) {
        VentaResponse response = ventaService.crear(request, authentication);
        return ResponseEntity.created(URI.create("/api/ventas/" + response.id())).body(response);
    }
    @GetMapping("/compensaciones-pendientes") public List<CompensacionPendienteResponse> compensacionesPendientes(Authentication authentication) { return ventaService.listarCompensacionesPendientes(authentication); }
    @PostMapping("/compensaciones-pendientes/reintentar-elegibles") public ReintentoCompensacionesResponse reintentarCompensacionesElegibles(Authentication authentication) { return ventaService.reintentarCompensacionesPendientes(authentication); }
    @PostMapping("/compensaciones-pendientes/{id}/reintentar") public CompensacionPendienteResponse reintentarCompensacion(@PathVariable Long id, Authentication authentication) { return ventaService.reintentarCompensacion(id, authentication); }
    @GetMapping("/operaciones/estado") public EstadoOperativoVentaResponse estadoOperativo(Authentication authentication) { return ventaService.estadoOperativo(authentication); }
    @PostMapping("/expirar-reservas-vencidas") public ExpiracionReservasResponse expirarReservasVencidas() { return ventaService.expirarReservasVencidas(); }
    @GetMapping public List<VentaResponse> listar(Authentication authentication) { return ventaService.listar(authentication); }
    @GetMapping("/{id}") public VentaResponse obtener(@PathVariable Long id, Authentication authentication) { return ventaService.obtener(id, authentication); }
    @GetMapping("/{id}/detalle") public VentaDetalleResponse detalle(@PathVariable Long id, Authentication authentication) { return ventaService.detalle(id, authentication); }
    @PatchMapping("/{id}/anular") public VentaResponse anular(@PathVariable Long id, Authentication authentication) { return ventaService.anular(id, authentication); }
    @PatchMapping("/{id}/confirmar-pago") public VentaResponse confirmarPago(@PathVariable Long id, Authentication authentication) { return ventaService.confirmarPago(id, authentication); }
    @PatchMapping("/{id}/expirar-reserva") public VentaResponse expirarReserva(@PathVariable Long id, Authentication authentication) { return ventaService.expirarReserva(id, authentication); }
}
