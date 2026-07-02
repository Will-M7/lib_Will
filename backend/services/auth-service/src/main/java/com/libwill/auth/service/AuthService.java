package com.libwill.auth.service;

import com.libwill.auth.dto.*;
import com.libwill.auth.entity.*;
import com.libwill.auth.repository.*;
import com.libwill.auth.security.JwtService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthService {
  private static final String PUBLIC_ROLE = "ROLE_CLIENTE";
  private static final Set<String> ADMIN_ASSIGNABLE_ROLES =
      Set.of("ROLE_CLIENTE", "ROLE_VENDEDOR", "ROLE_ADMIN", "ROLE_ADMIN_TIENDA");

  private final AuthenticationManager authManager; private final UsuarioRepository usuarios; private final RolRepository roles; private final PasswordEncoder encoder; private final JwtService jwt; private final UsuarioScopeService scopeService; private final AuditoriaClientService auditoria;

  public LoginResponse login(LoginRequest r) {
    try {
      authManager.authenticate(new UsernamePasswordAuthenticationToken(r.username(), r.password()));
    } catch (RuntimeException ex) {
      auditoria.registrar(evento(
          "LOGIN_FALLIDO", "Usuario", null, null, r.username(), null, null,
          null, "FALLIDO", null, "Credenciales invalidas o autenticacion rechazada"));
      throw ex;
    }
    var u = usuarios.findByUsername(r.username()).orElseThrow();
    LoginResponse response = new LoginResponse(
        jwt.generate(u),
        "Bearer",
        u.getUsername(),
        roleNames(u),
        jwt.expiresIn(),
        u.getId(),
        scopeService.clienteId(u.getId()),
        scopeService.tiendaIds(u.getId())
    );
    auditoria.registrar(evento(
        "LOGIN_EXITOSO", "Usuario", String.valueOf(u.getId()), u.getId(), u.getUsername(),
        String.join(",", roleNames(u)), response.clienteId(), null, "EXITOSO",
        "{\"username\":\"" + u.getUsername() + "\"}", null));
    return response;
  }

  @Transactional
  public UsuarioResponse register(RegisterRequest request) {
    return createUser(
        request.username(),
        request.email(),
        request.password(),
        request.nombres(),
        request.apellidos(),
        Set.of(PUBLIC_ROLE)
    );
  }

  @Transactional
  public UsuarioResponse createAdministrativeUser(AdminCreateUserRequest request) {
    if (!ADMIN_ASSIGNABLE_ROLES.containsAll(request.roles())) {
      throw new IllegalArgumentException("La solicitud contiene roles no permitidos");
    }
    UsuarioResponse response = createUser(
        request.username(),
        request.email(),
        request.password(),
        request.nombres(),
        request.apellidos(),
        request.roles()
    );
    auditoria.registrar(evento(
        "USUARIO_ADMINISTRATIVO_CREADO", "Usuario", String.valueOf(response.usuarioId()),
        response.usuarioId(), response.username(), String.join(",", response.roles()), response.clienteId(),
        null, "EXITOSO", "{\"username\":\"" + response.username() + "\"}", null));
    return response;
  }

  public UsuarioResponse me(String username) { return usuarios.findByUsername(username).map(this::toResponse).orElseThrow(); }

  @Transactional
  public UsuarioResponse asignarRolRepartidor(Long usuarioId) {
    Usuario usuario = usuarios.findById(usuarioId)
        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));
    Rol repartidor = roles.findByNombre("ROLE_REPARTIDOR")
        .orElseThrow(() -> new IllegalArgumentException("Rol ROLE_REPARTIDOR no configurado"));
    usuario.getRoles().add(repartidor);
    return toResponse(usuarios.save(usuario));
  }

  private UsuarioResponse createUser(
      String username,
      String email,
      String password,
      String nombres,
      String apellidos,
      Set<String> roleNames
  ) {
    if (usuarios.existsByUsername(username)) throw new IllegalArgumentException("Username ya existe");
    if (usuarios.existsByEmail(email)) throw new IllegalArgumentException("Email ya existe");
    Usuario usuario = Usuario.builder()
        .username(username)
        .email(email)
        .password(encoder.encode(password))
        .enabled(true)
        .nombres(nombres)
        .apellidos(apellidos)
        .roles(resolveRoles(roleNames))
        .build();
    return toResponse(usuarios.save(usuario));
  }

  private Set<Rol> resolveRoles(Set<String> names) {
    Set<Rol> out = new LinkedHashSet<>();
    for (String name : names) {
      out.add(roles.findByNombre(name)
          .orElseThrow(() -> new IllegalArgumentException("Rol no configurado: " + name)));
    }
    return out;
  }

  private UsuarioResponse toResponse(Usuario u) { return new UsuarioResponse(u.getId(),u.getUsername(),u.getEmail(),u.getEnabled(),u.getNombres(),u.getApellidos(),roleNames(u),scopeService.clienteId(u.getId()),scopeService.tiendaIds(u.getId())); }
  private List<String> roleNames(Usuario u) { return u.getRoles().stream().map(Rol::getNombre).toList(); }

  private AuditoriaEventoRequest evento(
      String accion,
      String entidad,
      String entidadId,
      Long usuarioId,
      String username,
      String roles,
      Long clienteId,
      String operacionId,
      String resultado,
      String detalleJson,
      String errorMensaje
  ) {
    return new AuditoriaEventoRequest(
        "auth-service",
        accion,
        entidad,
        entidadId,
        usuarioId,
        username,
        roles,
        null,
        null,
        clienteId,
        operacionId,
        null,
        null,
        null,
        null,
        resultado,
        detalleJson,
        errorMensaje
    );
  }
}
