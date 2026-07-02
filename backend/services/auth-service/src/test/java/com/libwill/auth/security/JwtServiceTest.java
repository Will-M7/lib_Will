package com.libwill.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.libwill.auth.entity.Rol;
import com.libwill.auth.entity.Usuario;
import com.libwill.auth.service.UsuarioScopeService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static final String SECRET = "LibWillJwtSecretForTests1234567890!";

    @Mock UsuarioScopeService scopeService;

    @Test
    void tokenIncludesUsuarioClienteAndTiendaClaims() {
        JwtService jwtService = new JwtService(
                new JwtProperties(SECRET, 3600000L, "libwill-auth-test"),
                scopeService
        );
        Usuario usuario = Usuario.builder()
                .id(21L)
                .username("cliente")
                .email("cliente@libwill.com")
                .roles(Set.of(Rol.builder().nombre("ROLE_CLIENTE").build()))
                .build();
        when(scopeService.clienteId(21L)).thenReturn(31L);
        when(scopeService.tiendaIds(21L)).thenReturn(List.of());

        String token = jwtService.generate(usuario);
        var claims = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("cliente");
        assertThat(claims.get("usuarioId", Integer.class)).isEqualTo(21);
        assertThat(claims.get("clienteId", Integer.class)).isEqualTo(31);
        assertThat(claims.get("tiendaIds", List.class)).isEmpty();
        assertThat(claims.get("roles", List.class)).containsExactly("ROLE_CLIENTE");
    }

    @Test
    void tokenIncludesActiveStoreScopeForStaffUsers() {
        JwtService jwtService = new JwtService(
                new JwtProperties(SECRET, 3600000L, "libwill-auth-test"),
                scopeService
        );
        Usuario usuario = Usuario.builder()
                .id(22L)
                .username("vendedor")
                .email("vendedor@libwill.com")
                .roles(Set.of(Rol.builder().nombre("ROLE_VENDEDOR").build()))
                .build();
        when(scopeService.tiendaIds(22L)).thenReturn(List.of(1L));
        when(scopeService.clienteId(22L)).thenReturn(null);

        String token = jwtService.generate(usuario);
        var claims = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.get("usuarioId", Integer.class)).isEqualTo(22);
        assertThat(claims.get("clienteId")).isNull();
        assertThat(claims.get("tiendaIds", List.class)).containsExactly(1);
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }
}
