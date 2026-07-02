package com.libwill.ventas.controller;

import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.MetodoPago;
import com.libwill.ventas.service.PagoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pagos")
public class PagoController {
    private final PagoService pagoService;

    @PostMapping("/online/rapida/{codigoSeguimiento}")
    public ResponseEntity<PagoResponse> registrarInvitado(@PathVariable String codigoSeguimiento,@Valid @RequestBody RegistrarPagoRequest request){var response=pagoService.registrarInvitado(codigoSeguimiento,request);return ResponseEntity.created(URI.create("/api/pagos/"+response.id())).body(response);}

    @PostMapping(value="/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public PagoResponse comprobanteInvitado(@PathVariable String codigoSeguimiento,@PathVariable Long pagoId,@RequestPart("archivo") MultipartFile archivo){return pagoService.subirComprobanteInvitado(codigoSeguimiento,pagoId,archivo);}

    @PostMapping("/ventas/{ventaId}")
    public ResponseEntity<PagoResponse> registrar(
            @PathVariable Long ventaId,
            @Valid @RequestBody RegistrarPagoRequest request,
            Authentication authentication
    ) {
        PagoResponse response = pagoService.registrar(ventaId, request, authentication);
        return ResponseEntity.created(URI.create("/api/pagos/" + response.id())).body(response);
    }

    @PostMapping(value = "/{pagoId}/comprobante", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PagoResponse subirComprobante(
            @PathVariable Long pagoId,
            @RequestPart("archivo") MultipartFile archivo,
            Authentication authentication
    ) {
        return pagoService.subirComprobante(pagoId, archivo, authentication);
    }

    @GetMapping("/{pagoId}")
    public PagoResponse obtener(@PathVariable Long pagoId, Authentication authentication) {
        return pagoService.obtener(pagoId, authentication);
    }

    @GetMapping("/ventas/{ventaId}")
    public List<PagoResponse> listarPorVenta(@PathVariable Long ventaId, Authentication authentication) {
        return pagoService.listarPorVenta(ventaId, authentication);
    }

    @GetMapping
    public Page<PagoResponse> listar(
            @RequestParam(required = false) EstadoPago estadoPago,
            @RequestParam(required = false) MetodoPago metodoPago,
            @RequestParam(required = false) Long tiendaId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long ventaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHasta,
            Pageable pageable,
            Authentication authentication
    ) {
        return pagoService.listar(new PagoFiltro(estadoPago, metodoPago, tiendaId, clienteId, ventaId, fechaDesde, fechaHasta), pageable, authentication);
    }

    @PatchMapping("/{pagoId}/aprobar")
    public PagoResponse aprobar(
            @PathVariable Long pagoId,
            @RequestBody(required = false) RevisarPagoRequest request,
            Authentication authentication
    ) {
        return pagoService.aprobar(pagoId, request, authentication);
    }

    @PatchMapping("/{pagoId}/rechazar")
    public PagoResponse rechazar(
            @PathVariable Long pagoId,
            @Valid @RequestBody RevisarPagoRequest request,
            Authentication authentication
    ) {
        return pagoService.rechazar(pagoId, request, authentication);
    }

    @GetMapping("/{pagoId}/comprobante")
    public ResponseEntity<Resource> descargarComprobante(@PathVariable Long pagoId, Authentication authentication) {
        PagoService.ComprobanteDescarga descarga = pagoService.obtenerComprobante(pagoId, authentication);
        MediaType mediaType = MediaType.parseMediaType(descarga.contentType());
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + descarga.filename() + "\"")
                .body(descarga.resource());
    }
}
