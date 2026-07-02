package com.libwill.auth.security;

import com.libwill.auth.entity.Usuario;
import com.libwill.auth.service.UsuarioScopeService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final JwtProperties props;
  private final UsuarioScopeService scopeService;
  public JwtService(JwtProperties props, UsuarioScopeService scopeService) {
    this.props = props;
    this.scopeService = scopeService;
  }
  public String generate(Usuario u) {
    Date now = new Date(); Date exp = new Date(now.getTime() + props.expiration());
    List<String> roles = u.getRoles().stream().map(r -> r.getNombre()).toList();
    Long clienteId = scopeService.clienteId(u.getId());
    List<Long> tiendaIds = scopeService.tiendaIds(u.getId());
    var builder = Jwts.builder().subject(u.getUsername()).issuer(props.issuer()).issuedAt(now).expiration(exp)
        .claim("roles", roles)
        .claim("email", u.getEmail())
        .claim("usuarioId", u.getId())
        .claim("tiendaIds", tiendaIds);
    if (clienteId != null) {
      builder.claim("clienteId", clienteId);
    }
    return builder.signWith(key(), Jwts.SIG.HS256).compact();
  }
  public Long expiresIn() { return props.expiration() / 1000; }
  private SecretKey key() { return Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8)); }
}
