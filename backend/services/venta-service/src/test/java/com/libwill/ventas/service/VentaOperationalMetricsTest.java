package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.libwill.ventas.entity.EstadoCompensacion;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.repository.CompensacionPendienteRepository;
import com.libwill.ventas.repository.VentaRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

@ExtendWith(MockitoExtension.class)
class VentaOperationalMetricsTest {
    @Mock CompensacionPendienteRepository compensacionRepository;
    @Mock VentaRepository ventaRepository;
    @Mock ObjectProvider<CircuitBreakerRegistry> circuitBreakerRegistryProvider;
    @Mock ObjectProvider<RetryRegistry> retryRegistryProvider;

    @Test
    void registraMetricasCriticasYEstadoOperativo() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        when(compensacionRepository.countByEstado(EstadoCompensacion.PENDIENTE)).thenReturn(3L);
        when(compensacionRepository.countByEstado(EstadoCompensacion.RESUELTA)).thenReturn(4L);
        when(ventaRepository.countByEstado(EstadoVenta.FALLIDA)).thenReturn(2L);
        when(ventaRepository.countByEstado(EstadoVenta.COMPENSACION_PENDIENTE)).thenReturn(1L);
        when(ventaRepository.countByEstado(EstadoVenta.EXPIRADA)).thenReturn(5L);

        VentaOperationalMetrics metrics = new VentaOperationalMetrics(
                registry,
                compensacionRepository,
                ventaRepository,
                circuitBreakerRegistryProvider,
                retryRegistryProvider
        );
        metrics.init();
        metrics.compensacionExitosa();
        metrics.compensacionFallida();
        metrics.ventaFallida();
        metrics.reservasExpiradas(2);

        assertThat(registry.counter("libwill_compensaciones_exitosas_total").count()).isEqualTo(1);
        assertThat(registry.counter("libwill_compensaciones_fallidas_total").count()).isEqualTo(1);
        assertThat(registry.counter("libwill_ventas_fallidas_total").count()).isEqualTo(1);
        assertThat(registry.counter("libwill_reservas_expiradas_total").count()).isEqualTo(2);
        assertThat(registry.get("libwill_compensaciones_pendientes").gauge().value()).isEqualTo(3);

        var estado = metrics.estadoOperativo();

        assertThat(estado.compensacionesPendientes()).isEqualTo(3);
        assertThat(estado.compensacionesResueltas()).isEqualTo(4);
        assertThat(estado.ventasFallidas()).isEqualTo(2);
        assertThat(estado.ventasEnCompensacionPendiente()).isEqualTo(1);
        assertThat(estado.reservasExpiradas()).isEqualTo(5);
    }
}
