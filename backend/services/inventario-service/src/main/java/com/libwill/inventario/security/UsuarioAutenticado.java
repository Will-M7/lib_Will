package com.libwill.inventario.security;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

public record UsuarioAutenticado(
        boolean autenticado,
        boolean admin,
        boolean adminTienda,
        boolean vendedor,
        boolean cliente,
        Long usuarioId,
        Long clienteId,
        List<Long> tiendaIds
) {
    public static UsuarioAutenticado from(Authentication authentication) {
        if (authentication == null) {
            return new UsuarioAutenticado(false, false, false, false, false, null, null, List.of());
        }
        List<String> authorities = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();
        Jwt jwt = authentication.getPrincipal() instanceof Jwt principal ? principal : null;
        return new UsuarioAutenticado(
                true,
                authorities.contains("ROLE_ADMIN") || authorities.contains("ROLE_INTERNAL"),
                authorities.contains("ROLE_ADMIN_TIENDA"),
                authorities.contains("ROLE_VENDEDOR"),
                authorities.contains("ROLE_CLIENTE"),
                claimLong(jwt, "usuarioId"),
                claimLong(jwt, "clienteId"),
                claimLongList(jwt, "tiendaIds")
        );
    }

    public boolean tieneTienda(Long tiendaId) {
        return tiendaId != null && tiendaIds.contains(tiendaId);
    }

    private static Long claimLong(Jwt jwt, String name) {
        if (jwt == null) {
            return null;
        }
        Object value = jwt.getClaims().get(name);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            return Long.valueOf(text);
        }
        return null;
    }

    private static List<Long> claimLongList(Jwt jwt, String name) {
        if (jwt == null) {
            return List.of();
        }
        Object value = jwt.getClaims().get(name);
        if (!(value instanceof List<?> values)) {
            return List.of();
        }
        return values.stream()
                .map(item -> {
                    if (item instanceof Number number) {
                        return number.longValue();
                    }
                    if (item instanceof String text && !text.isBlank()) {
                        return Long.valueOf(text);
                    }
                    return null;
                })
                .filter(item -> item != null)
                .toList();
    }
}
