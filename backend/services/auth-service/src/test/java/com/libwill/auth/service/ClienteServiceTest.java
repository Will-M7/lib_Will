package com.libwill.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.auth.dto.AuditoriaEventoRequest;
import com.libwill.auth.dto.ClienteRequest;
import com.libwill.auth.entity.Cliente;
import com.libwill.auth.entity.TipoDocumento;
import com.libwill.auth.repository.ClienteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock ClienteRepository clienteRepository;
    @Mock AuditoriaClientService auditoriaClientService;

    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        clienteService = new ClienteService(clienteRepository, auditoriaClientService);
    }

    @Test
    void createsClienteWithMigrationCompatibleLongId() {
        when(clienteRepository.findByTipoDocumentoAndNumeroDocumento(TipoDocumento.DNI, "12345678"))
                .thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente cliente = invocation.getArgument(0);
            cliente.setId(42L);
            cliente.setCreatedAt(LocalDateTime.now());
            cliente.setUpdatedAt(LocalDateTime.now());
            return cliente;
        });

        var response = clienteService.crear(new ClienteRequest(
                TipoDocumento.DNI,
                "12345678",
                "Ana",
                "Perez",
                null,
                null,
                "Lima",
                "ana@example.com",
                null,
                "999999999",
                null
        ));

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.usuarioId()).isNull();
        assertThat(response.activo()).isTrue();
        assertThat(response.createdAt()).isNotNull();
        assertThat(response.updatedAt()).isNotNull();
        verify(auditoriaClientService).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void findsClienteById() {
        Cliente cliente = cliente(42L, TipoDocumento.DNI, "12345678");
        when(clienteRepository.findById(42L)).thenReturn(Optional.of(cliente));

        var response = clienteService.obtener(42L);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.email()).isEqualTo("ana@example.com");
    }

    @Test
    void clientePuedeConsultarSuPropioCliente() {
        Cliente cliente = cliente(42L, TipoDocumento.DNI, "12345678");
        when(clienteRepository.findById(42L)).thenReturn(Optional.of(cliente));

        var response = clienteService.obtener(42L, authCliente(42L));

        assertThat(response.id()).isEqualTo(42L);
    }

    @Test
    void clienteNoPuedeConsultarClienteAjeno() {
        Cliente cliente = cliente(99L, TipoDocumento.DNI, "87654321");
        when(clienteRepository.findById(99L)).thenReturn(Optional.of(cliente));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> clienteService.obtener(99L, authCliente(42L)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("propio cliente");
    }

    @Test
    void findsClienteByDocumento() {
        Cliente cliente = cliente(42L, TipoDocumento.DNI, "12345678");
        when(clienteRepository.findByTipoDocumentoAndNumeroDocumento(TipoDocumento.DNI, "12345678"))
                .thenReturn(Optional.of(cliente));

        var response = clienteService.buscarPorDocumento(TipoDocumento.DNI, "12345678");

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.numeroDocumento()).isEqualTo("12345678");
    }

    private Cliente cliente(Long id, TipoDocumento tipo, String documento) {
        return Cliente.builder()
                .id(id)
                .tipoDocumento(tipo)
                .numeroDocumento(documento)
                .nombres("Ana")
                .apellidos("Perez")
                .correo("ana@example.com")
                .activo(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private JwtAuthenticationToken authCliente(Long clienteId) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .claims(claims -> claims.putAll(Map.of(
                        "sub", "cliente",
                        "roles", List.of("ROLE_CLIENTE"),
                        "usuarioId", 10L,
                        "clienteId", clienteId,
                        "tiendaIds", List.of()
                )))
                .build();
        return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_CLIENTE")));
    }
}
