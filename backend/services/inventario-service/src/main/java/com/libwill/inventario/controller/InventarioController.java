package com.libwill.inventario.controller;

import com.libwill.inventario.dto.DescuentoStockRequest;
import com.libwill.inventario.dto.ConfirmarReservaStockRequest;
import com.libwill.inventario.dto.IngresoStockRequest;
import com.libwill.inventario.dto.MovimientoInventarioResponse;
import com.libwill.inventario.dto.ReservaStockRequest;
import com.libwill.inventario.dto.ReposicionStockRequest;
import com.libwill.inventario.dto.StockResponse;
import com.libwill.inventario.service.InventarioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import com.libwill.inventario.dto.ProductoTiendaResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping("/tiendas/{tiendaId}/productos")
    public List<ProductoTiendaResponse> listarProductos(@PathVariable Long tiendaId, Authentication authentication) {
        return inventarioService.listarProductosTienda(tiendaId, authentication);
    }

    @GetMapping("/tiendas/{tiendaId}/productos/{productoId}/stock")
    public StockResponse obtenerStockPorTienda(@PathVariable Long tiendaId, @PathVariable Long productoId, Authentication authentication) {
        return inventarioService.obtenerStock(tiendaId, productoId, authentication);
    }

    @PostMapping("/tiendas/{tiendaId}/productos/{productoId}/ingresos")
    public StockResponse registrarIngresoPorTienda(
            @PathVariable Long tiendaId,
            @PathVariable Long productoId,
            @Valid @RequestBody IngresoStockRequest request, Authentication authentication) {
        return inventarioService.registrarIngreso(tiendaId, productoId, request, authentication);
    }

    @PostMapping("/descontar")
    public StockResponse descontar(@Valid @RequestBody DescuentoStockRequest request) {
        return inventarioService.descontar(request);
    }

    @PostMapping("/reservar")
    public StockResponse reservar(@Valid @RequestBody ReservaStockRequest request) {
        return inventarioService.reservar(request);
    }

    @PostMapping("/liberar-reserva")
    public StockResponse liberarReserva(@Valid @RequestBody ReservaStockRequest request) {
        return inventarioService.liberarReserva(request);
    }

    @PostMapping("/confirmar-reserva")
    public StockResponse confirmarReserva(@Valid @RequestBody ConfirmarReservaStockRequest request) {
        return inventarioService.confirmarReserva(request);
    }

    @PostMapping("/reponer")
    public StockResponse reponer(@Valid @RequestBody ReposicionStockRequest request) {
        return inventarioService.reponer(request);
    }

    @GetMapping("/movimientos")
    public List<MovimientoInventarioResponse> listarMovimientos() {
        return inventarioService.listarMovimientos();
    }

    @GetMapping("/tiendas/{tiendaId}/productos/{productoId}/movimientos")
    public List<MovimientoInventarioResponse> listarMovimientosPorTiendaYProducto(
            @PathVariable Long tiendaId,
            @PathVariable Long productoId) {
        return inventarioService.listarMovimientosPorProducto(tiendaId, productoId);
    }
}
