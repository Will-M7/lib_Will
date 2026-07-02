package com.libwill.inventario.client;

import com.libwill.inventario.dto.TiendaResumenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "tienda-service")
public interface TiendaClient {

    @GetMapping("/api/tiendas/{id}")
    TiendaResumenResponse obtenerTienda(@PathVariable("id") Long id);
}
