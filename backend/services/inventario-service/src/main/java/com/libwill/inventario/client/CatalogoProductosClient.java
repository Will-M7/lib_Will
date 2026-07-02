package com.libwill.inventario.client;

import com.libwill.inventario.dto.ProductoResumenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalogo-service", path = "/api/productos")
public interface CatalogoProductosClient {

    @GetMapping("/{id}")
    ProductoResumenResponse obtenerProducto(@PathVariable("id") Long id);
}
