package com.libwill.auth.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;

public record UsuarioAutenticado(
        boolean autenticado,
        boolean admin,
        boolean adminTienda,
        boolean vendedor,
        boolean cliente,
        boolean internal,
        Long usuarioId,
        Long clienteId,
        List<Long> tiendaIds
) {

    public static UsuarioAutenticado from(Authentication authentication) {
        if (authentication == null) {
            return new UsuarioAutenticado(false, false, false, false, false, false, null, null, List.of());
        }
        var authorities = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();
        Jwt jwt = authentication.getPrincipal() instanceof Jwt principal ? principal : null;
        return new UsuarioAutenticado(
                true,
                authorities.contains("ROLE_ADMIN"),
                authorities.contains("ROLE_ADMIN_TIENDA"),
                authorities.contains("ROLE_VENDEDOR"),
                authorities.contains("ROLE_CLIENTE"),
                authorities.contains("ROLE_INTERNAL"),
                claimLong(jwt, "usuarioId"),
                claimLong(jwt, "clienteId"),
                claimLongList(jwt, "tiendaIds")
        );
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

    public boolean tieneTienda(Long tiendaId) { return tiendaId != null && tiendaIds.contains(tiendaId); }

    private static List<Long> claimLongList(Jwt jwt, String name) {
        if (jwt == null || !(jwt.getClaims().get(name) instanceof List<?> values)) return List.of();
        return values.stream().map(value -> value instanceof Number n ? n.longValue() : Long.valueOf(value.toString())).toList();
    }
}
