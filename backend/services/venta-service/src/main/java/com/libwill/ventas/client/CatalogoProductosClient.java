package com.libwill.ventas.client;

import com.libwill.ventas.config.FeignAuthPropagationConfig;
import com.libwill.ventas.dto.ProductoResumenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalogo-service", path = "/api/productos", configuration = FeignAuthPropagationConfig.class)
public interface CatalogoProductosClient {
    @GetMapping("/{id}")
    ProductoResumenResponse obtenerProducto(@PathVariable("id") Long id);
}
