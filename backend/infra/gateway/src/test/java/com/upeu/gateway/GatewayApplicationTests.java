package com.upeu.gateway;

import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureWebTestClient
class GatewayApplicationTests {

    @Autowired
    WebTestClient webTestClient;

    @Test
    void contextLoads() {
    }

    @Test
    void clientesNoQuedaPublicoCompleto() {
        webTestClient.get().uri("/api/clientes")
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE")))
                .get().uri("/api/clientes")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void inventarioNoQuedaPublicoCompleto() {
        webTestClient.post().uri("/api/inventario/descontar")
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE")))
                .post().uri("/api/inventario/descontar")
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void rutasPublicasNecesariasNoExigenToken() {
        webTestClient.get().uri("/api/productos/publicos")
                .exchange()
                .expectStatus().value(status -> org.assertj.core.api.Assertions.assertThat(status).isNotIn(401, 403));

        webTestClient.post().uri("/api/ventas/online/rapida")
                .exchange()
                .expectStatus().value(status -> org.assertj.core.api.Assertions.assertThat(status).isNotIn(401, 403));
    }

    @Test
    void rutasTecnicasNoSonPublicasEnPerfilSeguro() {
        webTestClient.get().uri("/actuator/prometheus")
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.get().uri("/swagger-ui/index.html")
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_VENDEDOR")))
                .get().uri("/actuator/prometheus")
                .exchange()
                .expectStatus().isForbidden();
    }
}
