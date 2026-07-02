package com.libwill.inventario.service;

import com.libwill.inventario.client.CatalogoProductosClient;
import com.libwill.inventario.dto.ProductoResumenResponse;
import com.libwill.inventario.exception.BusinessException;
import com.libwill.inventario.exception.ResourceNotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogoProductoValidator {

    private final CatalogoProductosClient catalogoProductosClient;

    @CircuitBreaker(name = "catalogoProductos", fallbackMethod = "fallbackValidarProducto")
    @Retry(name = "catalogoProductos")
    public ProductoResumenResponse validarProducto(Long productoId) {
        ProductoResumenResponse producto = catalogoProductosClient.obtenerProducto(productoId);
        if (Boolean.FALSE.equals(producto.activo())) {
            throw new BusinessException("El producto " + productoId + " no esta activo en Catalogo");
        }
        return producto;
    }

    private ProductoResumenResponse fallbackValidarProducto(Long productoId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Producto no encontrado con id " + productoId);
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException(
                "No se pudo validar el producto porque catalogo-service no esta disponible.");
    }
}
