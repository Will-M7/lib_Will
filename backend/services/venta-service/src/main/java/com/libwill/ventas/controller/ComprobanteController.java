package com.libwill.ventas.controller;

import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.EstadoComprobante;
import com.libwill.ventas.entity.TipoComprobante;
import com.libwill.ventas.service.ComprobanteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comprobantes")
public class ComprobanteController {
    private final ComprobanteService comprobanteService;

    @PostMapping("/ventas/{ventaId}")
    public ResponseEntity<ComprobanteResponse> generar(@PathVariable Long ventaId, @Valid @RequestBody(required = false) GenerarComprobanteRequest request, Authentication authentication) {
        ComprobanteResponse response = comprobanteService.generar(ventaId, request, authentication);
        return ResponseEntity.created(URI.create("/api/comprobantes/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public ComprobanteResponse obtener(@PathVariable Long id, Authentication authentication) {
        return comprobanteService.obtener(id, authentication);
    }

    @GetMapping("/ventas/{ventaId}")
    public ComprobanteResponse obtenerPorVenta(@PathVariable Long ventaId, Authentication authentication) {
        return comprobanteService.obtenerPorVenta(ventaId, authentication);
    }

    @GetMapping
    public Page<ComprobanteResponse> listar(
            @RequestParam(required = false) TipoComprobante tipoComprobante,
            @RequestParam(required = false) EstadoComprobante estadoComprobante,
            @RequestParam(required = false) Long tiendaId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHasta,
            @RequestParam(required = false) String serie,
            @RequestParam(required = false) String numero,
            Pageable pageable,
            Authentication authentication
    ) {
        return comprobanteService.listar(new ComprobanteFiltro(tipoComprobante, estadoComprobante, tiendaId, clienteId, fechaDesde, fechaHasta, serie, numero), pageable, authentication);
    }

    @PatchMapping("/{id}/anular")
    public ComprobanteResponse anular(@PathVariable Long id, @Valid @RequestBody(required = false) AnularComprobanteRequest request, Authentication authentication) {
        return comprobanteService.anular(id, request, authentication);
    }

    @GetMapping(value = "/{id}/representacion", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> representacion(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(comprobanteService.representacion(id, authentication));
    }
}
