package com.libwill.auth.controller;

import com.libwill.auth.dto.ClienteRequest;
import com.libwill.auth.dto.ClienteResponse;
import com.libwill.auth.dto.ValidarDocumentoRequest;
import com.libwill.auth.dto.ValidarDocumentoResponse;
import com.libwill.auth.entity.TipoDocumento;
import com.libwill.auth.service.ClienteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public List<ClienteResponse> listar() {
        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse obtener(@PathVariable Long id, Authentication authentication) {
        return clienteService.obtener(id, authentication);
    }

    @GetMapping("/documento/{tipoDocumento}/{numeroDocumento}")
    public ClienteResponse buscarPorDocumento(
            @PathVariable TipoDocumento tipoDocumento,
            @PathVariable String numeroDocumento
    ) {
        return clienteService.buscarPorDocumento(tipoDocumento, numeroDocumento);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR', 'ADMIN_TIENDA')")
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse response = clienteService.crear(request);
        return ResponseEntity.created(URI.create("/api/clientes/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR', 'ADMIN_TIENDA')")
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return clienteService.actualizar(id, request);
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_TIENDA')")
    public ClienteResponse desactivar(@PathVariable Long id) {
        return clienteService.desactivar(id);
    }

    @PostMapping("/validar-documento")
    public ValidarDocumentoResponse validarDocumento(
            @Valid @RequestBody ValidarDocumentoRequest request
    ) {
        return clienteService.validarDocumento(request);
    }
}
