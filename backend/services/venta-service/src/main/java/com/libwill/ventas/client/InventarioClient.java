package com.libwill.ventas.client;

import com.libwill.ventas.config.FeignAuthPropagationConfig;
import com.libwill.ventas.dto.DescuentoStockRequest;
import com.libwill.ventas.dto.ConfirmarReservaStockRequest;
import com.libwill.ventas.dto.ReposicionStockRequest;
import com.libwill.ventas.dto.ReservaStockRequest;
import com.libwill.ventas.dto.StockResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "inventario-service", path = "/api/inventario", configuration = FeignAuthPropagationConfig.class)
public interface InventarioClient {
    @GetMapping("/tiendas/{tiendaId}/productos/{productoId}/stock")
    StockResponse obtenerStock(@PathVariable("tiendaId") Long tiendaId, @PathVariable("productoId") Long productoId);

    @PostMapping("/descontar") StockResponse descontar(@RequestBody DescuentoStockRequest request);

    @PostMapping("/reservar") StockResponse reservar(@RequestBody ReservaStockRequest request);

    @PostMapping("/liberar-reserva") StockResponse liberarReserva(@RequestBody ReservaStockRequest request);

    @PostMapping("/confirmar-reserva") StockResponse confirmarReserva(@RequestBody ConfirmarReservaStockRequest request);

    @PostMapping("/reponer") StockResponse reponer(@RequestBody ReposicionStockRequest request);
}
