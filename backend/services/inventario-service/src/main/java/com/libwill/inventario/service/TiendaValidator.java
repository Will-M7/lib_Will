package com.libwill.inventario.service;

import com.libwill.inventario.client.TiendaClient;
import com.libwill.inventario.dto.TiendaResumenResponse;
import com.libwill.inventario.exception.BusinessException;
import com.libwill.inventario.exception.ResourceNotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TiendaValidator {

    private final TiendaClient tiendaClient;

    @CircuitBreaker(name = "tiendaService", fallbackMethod = "fallbackValidarTienda")
    @Retry(name = "tiendaService")
    public TiendaResumenResponse validarTiendaOperativa(Long tiendaId) {
        TiendaResumenResponse tienda = tiendaClient.obtenerTienda(tiendaId);
        if ("INACTIVA".equals(tienda.estado()) || "MANTENIMIENTO".equals(tienda.estado())) {
            throw new BusinessException("La tienda " + tiendaId + " no permite movimientos de stock porque esta " + tienda.estado());
        }
        return tienda;
    }

    private TiendaResumenResponse fallbackValidarTienda(Long tiendaId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("Tienda no encontrada con id " + tiendaId);
        }
        if (throwable instanceof BusinessException businessException) {
            throw businessException;
        }
        throw new BusinessException("No se pudo validar la tienda porque tienda-service no esta disponible.");
    }
}
