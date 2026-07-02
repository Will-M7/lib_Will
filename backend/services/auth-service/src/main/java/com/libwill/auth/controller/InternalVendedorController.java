package com.libwill.auth.controller;

import com.libwill.auth.dto.VendedorTiendaResponse;
import com.libwill.auth.repository.UsuarioRepository;
import com.libwill.auth.service.UsuarioScopeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;

@RestController @RequiredArgsConstructor @RequestMapping("/api/auth/internal/tiendas")
public class InternalVendedorController {
    private final UsuarioRepository usuarios;
    private final UsuarioScopeService scopes;
    @Value("${internal.api-key:libwill-internal-dev}") private String internalApiKey;
    @GetMapping("/{tiendaId}/vendedores")
    public List<VendedorTiendaResponse> listar(@PathVariable Long tiendaId, @RequestHeader("X-Internal-Api-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) throw new AccessDeniedException("Credencial interna invalida");
        return usuarios.findVendedoresActivosByTienda(tiendaId).stream().map(u ->
            new VendedorTiendaResponse(u.getId(), ((u.getNombres() == null ? "" : u.getNombres()) + " " + (u.getApellidos() == null ? "" : u.getApellidos())).trim(),
                u.getEmail(), scopes.tiendaIds(u.getId()), u.getEnabled())).toList();
    }
}
