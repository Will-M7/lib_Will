package com.libwill.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.auth.client.AuditoriaClient;
import com.libwill.auth.dto.AdminCreateUserRequest;
import com.libwill.auth.dto.AuditoriaEventoRequest;
import com.libwill.auth.dto.LoginRequest;
import com.libwill.auth.dto.RegisterRequest;
import com.libwill.auth.entity.Rol;
import com.libwill.auth.entity.Usuario;
import com.libwill.auth.repository.RolRepository;
import com.libwill.auth.repository.UsuarioRepository;
import com.libwill.auth.security.JwtService;
import java.util.Optional;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock UsuarioRepository usuarioRepository;
    @Mock RolRepository rolRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock UsuarioScopeService scopeService;
    @Mock AuditoriaClientService auditoriaClientService;
    @Mock AuditoriaClient auditoriaClient;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                authenticationManager,
                usuarioRepository,
                rolRepository,
                passwordEncoder,
                jwtService,
                scopeService,
                auditoriaClientService
        );
    }

    @Test
    void publicRegistrationAlwaysAssignsClienteRole() {
        Rol cliente = Rol.builder().id(1L).nombre("ROLE_CLIENTE").build();
        when(rolRepository.findByNombre("ROLE_CLIENTE")).thenReturn(Optional.of(cliente));
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(10L);
            return usuario;
        });

        var response = authService.register(new RegisterRequest(
                "cliente",
                "cliente@libwill.com",
                "password",
                "Cliente",
                "Prueba"
        ));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        org.mockito.Mockito.verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getRoles())
                .extracting(Rol::getNombre)
                .containsExactly("ROLE_CLIENTE");
        assertThat(response.roles()).containsExactly("ROLE_CLIENTE");
    }

    @Test
    void loginReturnsUsuarioAndScopeFields() {
        Rol vendedor = Rol.builder().id(2L).nombre("ROLE_VENDEDOR").build();
        Usuario usuario = Usuario.builder()
                .id(11L)
                .username("vendedor")
                .email("vendedor@libwill.com")
                .password("encoded")
                .enabled(true)
                .roles(Set.of(vendedor))
                .build();
        when(usuarioRepository.findByUsername("vendedor")).thenReturn(Optional.of(usuario));
        when(jwtService.generate(usuario)).thenReturn("token");
        when(jwtService.expiresIn()).thenReturn(3600L);
        when(scopeService.clienteId(11L)).thenReturn(null);
        when(scopeService.tiendaIds(11L)).thenReturn(List.of(1L));

        var response = authService.login(new LoginRequest("vendedor", "password"));

        assertThat(response.accessToken()).isEqualTo("token");
        assertThat(response.usuarioId()).isEqualTo(11L);
        assertThat(response.clienteId()).isNull();
        assertThat(response.tiendaIds()).containsExactly(1L);
        verify(auditoriaClientService).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void loginAdminReturnsUsuarioWithoutStoreRestriction() {
        Rol admin = Rol.builder().id(1L).nombre("ROLE_ADMIN").build();
        Usuario usuario = Usuario.builder()
                .id(10L)
                .username("admin")
                .email("admin@libwill.com")
                .enabled(true)
                .roles(Set.of(admin))
                .build();
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));
        when(jwtService.generate(usuario)).thenReturn("token");
        when(jwtService.expiresIn()).thenReturn(3600L);
        when(scopeService.clienteId(10L)).thenReturn(null);
        when(scopeService.tiendaIds(10L)).thenReturn(List.of());

        var response = authService.login(new LoginRequest("admin", "password"));

        assertThat(response.usuarioId()).isEqualTo(10L);
        assertThat(response.roles()).containsExactly("ROLE_ADMIN");
        assertThat(response.clienteId()).isNull();
        assertThat(response.tiendaIds()).isEmpty();
    }

    @Test
    void loginAdminTiendaReturnsAssignedStoreScope() {
        Rol adminTienda = Rol.builder().id(3L).nombre("ROLE_ADMIN_TIENDA").build();
        Usuario usuario = Usuario.builder()
                .id(12L)
                .username("admin.tienda")
                .email("admin.tienda@libwill.com")
                .enabled(true)
                .roles(Set.of(adminTienda))
                .build();
        when(usuarioRepository.findByUsername("admin.tienda")).thenReturn(Optional.of(usuario));
        when(jwtService.generate(usuario)).thenReturn("token");
        when(jwtService.expiresIn()).thenReturn(3600L);
        when(scopeService.clienteId(12L)).thenReturn(null);
        when(scopeService.tiendaIds(12L)).thenReturn(List.of(1L));

        var response = authService.login(new LoginRequest("admin.tienda", "password"));

        assertThat(response.usuarioId()).isEqualTo(12L);
        assertThat(response.roles()).containsExactly("ROLE_ADMIN_TIENDA");
        assertThat(response.tiendaIds()).containsExactly(1L);
    }

    @Test
    void loginClienteReturnsAssociatedClienteId() {
        Rol cliente = Rol.builder().id(4L).nombre("ROLE_CLIENTE").build();
        Usuario usuario = Usuario.builder()
                .id(13L)
                .username("cliente")
                .email("cliente@libwill.com")
                .enabled(true)
                .roles(Set.of(cliente))
                .build();
        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(usuario));
        when(jwtService.generate(usuario)).thenReturn("token");
        when(jwtService.expiresIn()).thenReturn(3600L);
        when(scopeService.clienteId(13L)).thenReturn(31L);
        when(scopeService.tiendaIds(13L)).thenReturn(List.of());

        var response = authService.login(new LoginRequest("cliente", "password"));

        assertThat(response.usuarioId()).isEqualTo(13L);
        assertThat(response.roles()).containsExactly("ROLE_CLIENTE");
        assertThat(response.clienteId()).isEqualTo(31L);
        assertThat(response.tiendaIds()).isEmpty();
    }

    @Test
    void meReturnsUsuarioClienteAndTiendaScope() {
        Rol adminTienda = Rol.builder().id(3L).nombre("ROLE_ADMIN_TIENDA").build();
        Usuario usuario = Usuario.builder()
                .id(12L)
                .username("admin.tienda")
                .email("admin.tienda@libwill.com")
                .enabled(true)
                .roles(Set.of(adminTienda))
                .build();
        when(usuarioRepository.findByUsername("admin.tienda")).thenReturn(Optional.of(usuario));
        when(scopeService.clienteId(12L)).thenReturn(null);
        when(scopeService.tiendaIds(12L)).thenReturn(List.of(1L));

        var response = authService.me("admin.tienda");

        assertThat(response.usuarioId()).isEqualTo(12L);
        assertThat(response.roles()).containsExactly("ROLE_ADMIN_TIENDA");
        assertThat(response.clienteId()).isNull();
        assertThat(response.tiendaIds()).containsExactly(1L);
    }

    @Test
    void administrativeCreationRejectsUnknownRoles() {
        AdminCreateUserRequest request = new AdminCreateUserRequest(
                "externo",
                "externo@libwill.com",
                "password",
                "Externo",
                "Prueba",
                Set.of("ROLE_SUPERADMIN")
        );

        assertThatThrownBy(() -> authService.createAdministrativeUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("roles no permitidos");
    }

    @Test
    void auditoriaFallidaNoRompeLoginExitoso() {
        Rol vendedor = Rol.builder().id(2L).nombre("ROLE_VENDEDOR").build();
        Usuario usuario = Usuario.builder()
                .id(11L)
                .username("vendedor")
                .email("vendedor@libwill.com")
                .enabled(true)
                .roles(Set.of(vendedor))
                .build();
        when(usuarioRepository.findByUsername("vendedor")).thenReturn(Optional.of(usuario));
        when(jwtService.generate(usuario)).thenReturn("token");
        when(jwtService.expiresIn()).thenReturn(3600L);
        when(scopeService.clienteId(11L)).thenReturn(null);
        when(scopeService.tiendaIds(11L)).thenReturn(List.of(1L));
        AuthService serviceConAuditoriaReal = new AuthService(
                authenticationManager,
                usuarioRepository,
                rolRepository,
                passwordEncoder,
                jwtService,
                scopeService,
                new AuditoriaClientService(auditoriaClient)
        );
        doThrow(new RuntimeException("auditoria no disponible"))
                .when(auditoriaClient).registrar(any(AuditoriaEventoRequest.class));

        var response = serviceConAuditoriaReal.login(new LoginRequest("vendedor", "password"));

        assertThat(response.accessToken()).isEqualTo("token");
    }
}
