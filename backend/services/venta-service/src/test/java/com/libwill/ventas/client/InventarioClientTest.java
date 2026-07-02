package com.libwill.ventas.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

class InventarioClientTest {

    @Test
    void consultaStockConTiendaYProducto() throws NoSuchMethodException {
        Method method = InventarioClient.class.getMethod("obtenerStock", Long.class, Long.class);
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        PathVariable tiendaPathVariable = method.getParameters()[0].getAnnotation(PathVariable.class);
        PathVariable productoPathVariable = method.getParameters()[1].getAnnotation(PathVariable.class);

        assertThat(mapping.value()).containsExactly("/tiendas/{tiendaId}/productos/{productoId}/stock");
        assertThat(tiendaPathVariable.value()).isEqualTo("tiendaId");
        assertThat(productoPathVariable.value()).isEqualTo("productoId");
    }
}
