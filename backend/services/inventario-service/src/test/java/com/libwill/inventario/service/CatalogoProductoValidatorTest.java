package com.libwill.inventario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.libwill.inventario.client.CatalogoProductosClient;
import com.libwill.inventario.dto.ProductoResumenResponse;
import com.libwill.inventario.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.openfeign.FeignClient;

@ExtendWith(MockitoExtension.class)
class CatalogoProductoValidatorTest {

    @Mock CatalogoProductosClient catalogoProductosClient;

    @Test
    void usaRutaOficialDeProductos() {
        FeignClient annotation = CatalogoProductosClient.class.getAnnotation(FeignClient.class);

        assertThat(annotation.name()).isEqualTo("catalogo-service");
        assertThat(annotation.path()).isEqualTo("/api/productos");
    }

    @Test
    void rechazaProductoInactivo() {
        when(catalogoProductosClient.obtenerProducto(9L)).thenReturn(
                new ProductoResumenResponse(
                        9L, "Producto inactivo", "INACTIVO-9",
                        BigDecimal.TEN, false, 1L
                )
        );

        CatalogoProductoValidator validator = new CatalogoProductoValidator(catalogoProductosClient);

        assertThatThrownBy(() -> validator.validarProducto(9L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no esta activo");
    }
}
