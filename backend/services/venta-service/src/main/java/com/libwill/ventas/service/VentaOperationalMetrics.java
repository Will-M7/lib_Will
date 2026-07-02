package com.libwill.ventas.service;

import com.libwill.ventas.dto.EstadoOperativoVentaResponse;
import com.libwill.ventas.entity.EstadoCompensacion;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.repository.CompensacionPendienteRepository;
import com.libwill.ventas.repository.VentaRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VentaOperationalMetrics {
    private final MeterRegistry meterRegistry;
    private final CompensacionPendienteRepository compensacionRepository;
    private final VentaRepository ventaRepository;
    private final ObjectProvider<CircuitBreakerRegistry> circuitBreakerRegistryProvider;
    private final ObjectProvider<RetryRegistry> retryRegistryProvider;

    private Counter compensacionesExitosas;
    private Counter compensacionesFallidas;
    private Counter retriesFeign;
    private Counter ventasFallidas;
    private Counter reservasExpiradas;

    @PostConstruct
    void init() {
        compensacionesExitosas = Counter.builder("libwill_compensaciones_exitosas_total")
                .description("Compensaciones resueltas correctamente")
                .register(meterRegistry);
        compensacionesFallidas = Counter.builder("libwill_compensaciones_fallidas_total")
                .description("Reintentos o compensaciones inmediatas fallidas")
                .register(meterRegistry);
        retriesFeign = Counter.builder("libwill_feign_retries_total")
                .description("Eventos de retry Resilience4j sobre clientes Feign")
                .register(meterRegistry);
        ventasFallidas = Counter.builder("libwill_ventas_fallidas_total")
                .description("Ventas que terminaron en estado fallido o compensacion pendiente")
                .register(meterRegistry);
        reservasExpiradas = Counter.builder("libwill_reservas_expiradas_total")
                .description("Reservas online expiradas")
                .register(meterRegistry);

        Gauge.builder("libwill_compensaciones_pendientes", compensacionRepository,
                        repo -> repo.countByEstado(EstadoCompensacion.PENDIENTE))
                .description("Cantidad actual de compensaciones pendientes")
                .register(meterRegistry);
        Gauge.builder("libwill_ventas_fallidas", ventaRepository, repo -> repo.countByEstado(EstadoVenta.FALLIDA))
                .description("Cantidad actual de ventas fallidas")
                .register(meterRegistry);
        Gauge.builder("libwill_reservas_expiradas", ventaRepository, repo -> repo.countByEstado(EstadoVenta.EXPIRADA))
                .description("Cantidad actual de reservas expiradas")
                .register(meterRegistry);
        Gauge.builder("libwill_circuitbreakers_abiertos", this, VentaOperationalMetrics::circuitBreakersAbiertos)
                .description("Cantidad de circuit breakers abiertos en venta-service")
                .register(meterRegistry);

        RetryRegistry retryRegistry = retryRegistryProvider.getIfAvailable();
        if (retryRegistry != null) {
            retryRegistry.getAllRetries().forEach(retry -> retry.getEventPublisher()
                    .onRetry(event -> retriesFeign.increment()));
        }
    }

    public void compensacionExitosa() {
        compensacionesExitosas.increment();
    }

    public void compensacionFallida() {
        compensacionesFallidas.increment();
    }

    public void ventaFallida() {
        ventasFallidas.increment();
    }

    public void reservasExpiradas(int cantidad) {
        if (cantidad > 0) {
            reservasExpiradas.increment(cantidad);
        }
    }

    public long circuitBreakersAbiertos() {
        CircuitBreakerRegistry registry = circuitBreakerRegistryProvider.getIfAvailable();
        if (registry == null) {
            return 0;
        }
        return registry.getAllCircuitBreakers().stream()
                .filter(circuitBreaker -> circuitBreaker.getState() == io.github.resilience4j.circuitbreaker.CircuitBreaker.State.OPEN)
                .count();
    }

    public EstadoOperativoVentaResponse estadoOperativo() {
        return new EstadoOperativoVentaResponse(
                compensacionRepository.countByEstado(EstadoCompensacion.PENDIENTE),
                compensacionRepository.countByEstado(EstadoCompensacion.RESUELTA),
                ventaRepository.countByEstado(EstadoVenta.FALLIDA),
                ventaRepository.countByEstado(EstadoVenta.COMPENSACION_PENDIENTE),
                ventaRepository.countByEstado(EstadoVenta.EXPIRADA),
                circuitBreakersAbiertos(),
                LocalDateTime.now()
        );
    }
}
