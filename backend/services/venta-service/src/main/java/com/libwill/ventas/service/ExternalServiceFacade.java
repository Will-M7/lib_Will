package com.libwill.ventas.service;

import com.libwill.ventas.client.CatalogoProductosClient;
import com.libwill.ventas.client.ClienteClient;
import com.libwill.ventas.client.InventarioClient;
import com.libwill.ventas.client.TiendaClient;
import com.libwill.ventas.dto.ClienteResumenResponse;
import com.libwill.ventas.dto.DescuentoStockRequest;
import com.libwill.ventas.dto.ConfirmarReservaStockRequest;
import com.libwill.ventas.dto.ProductoResumenResponse;
import com.libwill.ventas.dto.ReposicionStockRequest;
import com.libwill.ventas.dto.ReservaStockRequest;
import com.libwill.ventas.dto.StockResponse;
import com.libwill.ventas.dto.TerminalPosResumenResponse;
import com.libwill.ventas.dto.TiendaResumenResponse;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.exception.ResourceNotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExternalServiceFacade {

    private final CatalogoProductosClient catalogoProductosClient;
    private final ClienteClient clienteClient;
    private final InventarioClient inventarioClient;
    private final TiendaClient tiendaClient;

    @CircuitBreaker(name = "catalogoProductos", fallbackMethod = "fallbackProducto")
    @Retry(name = "catalogoProductos")
    public ProductoResumenResponse obtenerProducto(Long id) {
        ProductoResumenResponse producto = catalogoProductosClient.obtenerProducto(id);
        if (Boolean.FALSE.equals(producto.activo())) {
            throw new BusinessException("El producto " + id + " no esta activo");
        }
        return producto;
    }

    @CircuitBreaker(name = "clientes", fallbackMethod = "fallbackCliente")
    @Retry(name = "clientes")
    public ClienteResumenResponse obtenerCliente(Long id) {
        ClienteResumenResponse cliente = clienteClient.obtenerCliente(id);
        if (Boolean.FALSE.equals(cliente.activo())) {
            throw new BusinessException("El cliente " + id + " no esta activo");
        }
        return cliente;
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackStock")
    @Retry(name = "inventario")
    public StockResponse obtenerStock(Long tiendaId, Long productoId) {
        return inventarioClient.obtenerStock(tiendaId, productoId);
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackDescuento")
    public StockResponse descontarStock(DescuentoStockRequest request) {
        return inventarioClient.descontar(request);
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackReserva")
    public StockResponse reservarStock(ReservaStockRequest request) {
        return inventarioClient.reservar(request);
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackReserva")
    public StockResponse liberarReserva(ReservaStockRequest request) {
        return inventarioClient.liberarReserva(request);
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackConfirmacionReserva")
    public StockResponse confirmarReserva(ConfirmarReservaStockRequest request) {
        return inventarioClient.confirmarReserva(request);
    }

    @CircuitBreaker(name = "inventario", fallbackMethod = "fallbackReposicion")
    public StockResponse reponerStock(ReposicionStockRequest request) {
        return inventarioClient.reponer(request);
    }

    @CircuitBreaker(name = "tiendaService", fallbackMethod = "fallbackTienda")
    @Retry(name = "tiendaService")
    public TiendaResumenResponse validarTiendaParaVenta(Long tiendaId) {
        TiendaResumenResponse tienda = tiendaClient.obtenerTienda(tiendaId);
        if ("INACTIVA".equals(tienda.estado()) || "MANTENIMIENTO".equals(tienda.estado())) {
            throw new BusinessException("La tienda " + tiendaId + " no permite ventas porque esta " + tienda.estado());
        }
        return tienda;
    }

    @CircuitBreaker(name = "tiendaService", fallbackMethod = "fallbackTerminal")
    @Retry(name = "tiendaService")
    public TerminalPosResumenResponse validarTerminalParaVenta(Long tiendaId, Long terminalId) {
        TerminalPosResumenResponse terminal = tiendaClient.obtenerTerminal(tiendaId, terminalId);
        if (Boolean.FALSE.equals(terminal.activo())) {
            throw new BusinessException("La terminal " + terminalId + " no esta activa");
        }
        return terminal;
    }

    private ProductoResumenResponse fallbackProducto(Long id, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Producto no encontrado con id " + id);
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException(
                "No se pudo consultar el producto porque catalogo-service no esta disponible.");
    }

    private ClienteResumenResponse fallbackCliente(Long id, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Cliente no encontrado con id " + id);
        }
        if (throwable instanceof FeignException.Unauthorized
                || throwable instanceof FeignException.Forbidden) {
            throw new BusinessException(
                    "Auth rechazo la consulta del cliente por falta de autorizacion.");
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException(
                "No se pudo consultar el cliente porque auth-service no esta disponible.");
    }

    private StockResponse fallbackStock(Long tiendaId, Long productoId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Stock no encontrado para producto " + productoId + " en tienda " + tiendaId);
        }
        throw new BusinessException(
                "No se pudo validar o descontar stock porque inventario-service no esta disponible.");
    }

    private StockResponse fallbackDescuento(
            DescuentoStockRequest request,
            Throwable throwable
    ) {
        if (throwable instanceof FeignException.Conflict) {
            throw new BusinessException("Inventario reporto conflicto de concurrencia al descontar stock");
        }
        if (throwable instanceof FeignException.BadRequest) {
            throw new BusinessException("Inventario rechazo el descuento de stock");
        }
        throw new BusinessException(
                "No se pudo validar o descontar stock porque inventario-service no esta disponible.");
    }

    private StockResponse fallbackReserva(
            ReservaStockRequest request,
            Throwable throwable
    ) {
        if (throwable instanceof FeignException.Conflict) {
            throw new BusinessException("Inventario reporto conflicto de concurrencia al operar la reserva");
        }
        if (throwable instanceof FeignException.BadRequest) {
            throw new BusinessException("Inventario rechazo la operacion de reserva");
        }
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Stock no encontrado para producto " + request.productoId() + " en tienda " + request.tiendaId());
        }
        throw new BusinessException(
                "No se pudo operar la reserva porque inventario-service no esta disponible.");
    }

    private StockResponse fallbackConfirmacionReserva(
            ConfirmarReservaStockRequest request,
            Throwable throwable
    ) {
        if (throwable instanceof FeignException.Conflict) {
            throw new BusinessException("Inventario reporto conflicto de concurrencia al confirmar la reserva");
        }
        if (throwable instanceof FeignException.BadRequest) {
            throw new BusinessException("Inventario rechazo la confirmacion de reserva");
        }
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Stock no encontrado para producto " + request.productoId() + " en tienda " + request.tiendaId());
        }
        throw new BusinessException(
                "No se pudo confirmar la reserva porque inventario-service no esta disponible.");
    }

    private StockResponse fallbackReposicion(
            ReposicionStockRequest request,
            Throwable throwable
    ) {
        if (throwable instanceof FeignException.Conflict) {
            throw new BusinessException("Inventario reporto conflicto de concurrencia al reponer stock");
        }
        if (throwable instanceof FeignException.BadRequest) {
            throw new BusinessException("Inventario rechazo la reposicion de stock");
        }
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Stock no encontrado para producto " + request.productoId() + " en tienda " + request.tiendaId());
        }
        throw new BusinessException(
                "No se pudo reponer stock porque inventario-service no esta disponible.");
    }

    private TiendaResumenResponse fallbackTienda(Long tiendaId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Tienda no encontrada con id " + tiendaId);
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException("No se pudo validar la tienda porque tienda-service no esta disponible.");
    }

    private TerminalPosResumenResponse fallbackTerminal(Long tiendaId, Long terminalId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Terminal " + terminalId + " no encontrada para tienda " + tiendaId);
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException("No se pudo validar la terminal porque tienda-service no esta disponible.");
    }
}
