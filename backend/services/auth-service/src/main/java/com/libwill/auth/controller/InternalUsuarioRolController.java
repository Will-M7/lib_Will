package com.libwill.auth.controller;

import com.libwill.auth.dto.UsuarioResponse;
import com.libwill.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/internal/usuarios")
public class InternalUsuarioRolController {
    private final AuthService authService;
    @Value("${internal.api-key:libwill-internal-dev}") private String internalApiKey;

    @PatchMapping("/{usuarioId}/roles/repartidor")
    public UsuarioResponse asignarRepartidor(
            @PathVariable Long usuarioId,
            @RequestHeader("X-Internal-Api-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            throw new AccessDeniedException("Credencial interna invalida");
        }
        return authService.asignarRolRepartidor(usuarioId);
    }
}
