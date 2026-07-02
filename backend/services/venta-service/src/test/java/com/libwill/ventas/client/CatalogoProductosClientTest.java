package com.libwill.ventas.client;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.openfeign.FeignClient;

class CatalogoProductosClientTest {

    @Test
    void usaDiscoveryTemporalConRutaOficialDeProductos() {
        FeignClient annotation = CatalogoProductosClient.class.getAnnotation(FeignClient.class);

        assertThat(annotation.name()).isEqualTo("catalogo-service");
        assertThat(annotation.path()).isEqualTo("/api/productos");
    }
}
