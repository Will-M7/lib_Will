package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.libwill.ventas.entity.OutboxStatus;
import com.libwill.ventas.repository.OutboxEventRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxMetricsTest {
    @Mock OutboxEventRepository outboxRepository;

    @Test
    void registraMetricasOutbox() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        when(outboxRepository.countByStatus(OutboxStatus.PENDIENTE)).thenReturn(2L);
        when(outboxRepository.countByStatus(OutboxStatus.PROCESADO)).thenReturn(3L);
        when(outboxRepository.countByStatus(OutboxStatus.FALLIDO)).thenReturn(1L);
        OutboxMetrics metrics = new OutboxMetrics(registry, outboxRepository);

        metrics.init();
        metrics.registrado();
        metrics.procesado();
        metrics.fallido();

        assertThat(registry.counter("libwill_outbox_eventos_registrados_total").count()).isEqualTo(1);
        assertThat(registry.counter("libwill_outbox_eventos_procesados_total").count()).isEqualTo(1);
        assertThat(registry.counter("libwill_outbox_eventos_fallidos_total").count()).isEqualTo(1);
        assertThat(registry.get("libwill_outbox_eventos_pendientes").gauge().value()).isEqualTo(2);
        assertThat(registry.get("libwill_outbox_eventos_procesados").gauge().value()).isEqualTo(3);
        assertThat(registry.get("libwill_outbox_eventos_fallidos").gauge().value()).isEqualTo(1);
    }
}
