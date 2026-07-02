package com.libwill.ventas.client;

import com.libwill.ventas.config.FeignAuthPropagationConfig;
import com.libwill.ventas.dto.TerminalPosResumenResponse;
import com.libwill.ventas.dto.TiendaResumenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "tienda-service", configuration = FeignAuthPropagationConfig.class)
public interface TiendaClient {

    @GetMapping("/api/tiendas/{id}")
    TiendaResumenResponse obtenerTienda(@PathVariable("id") Long id);

    @GetMapping("/api/tiendas/{tiendaId}/terminales/{terminalId}")
    TerminalPosResumenResponse obtenerTerminal(
            @PathVariable("tiendaId") Long tiendaId,
            @PathVariable("terminalId") Long terminalId
    );
}
