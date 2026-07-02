package com.libwill.ventas.client;

import com.libwill.ventas.config.FeignAuthRelayConfig;
import com.libwill.ventas.dto.ClienteResumenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "auth-service",
        contextId = "clienteClient",
        path = "/api/clientes",
        configuration = FeignAuthRelayConfig.class
)
public interface ClienteClient {
    @GetMapping("/{id}") ClienteResumenResponse obtenerCliente(@PathVariable("id") Long id);
}
