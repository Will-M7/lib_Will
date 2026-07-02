package com.libwill.ventas.service;

import com.libwill.ventas.entity.OutboxStatus;
import com.libwill.ventas.repository.OutboxEventRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxMetrics {
    private final MeterRegistry meterRegistry;
    private final OutboxEventRepository outboxRepository;

    private Counter registrados;
    private Counter procesados;
    private Counter fallidos;

    @PostConstruct
    void init() {
        registrados = Counter.builder("libwill_outbox_eventos_registrados_total")
                .description("Eventos outbox registrados")
                .register(meterRegistry);
        procesados = Counter.builder("libwill_outbox_eventos_procesados_total")
                .description("Eventos outbox marcados como procesados")
                .register(meterRegistry);
        fallidos = Counter.builder("libwill_outbox_eventos_fallidos_total")
                .description("Eventos outbox que fallaron en procesamiento interno")
                .register(meterRegistry);
        Gauge.builder("libwill_outbox_eventos_pendientes", outboxRepository, repo -> repo.countByStatus(OutboxStatus.PENDIENTE))
                .description("Eventos outbox pendientes")
                .register(meterRegistry);
        Gauge.builder("libwill_outbox_eventos_procesados", outboxRepository, repo -> repo.countByStatus(OutboxStatus.PROCESADO))
                .description("Eventos outbox procesados")
                .register(meterRegistry);
        Gauge.builder("libwill_outbox_eventos_fallidos", outboxRepository, repo -> repo.countByStatus(OutboxStatus.FALLIDO))
                .description("Eventos outbox fallidos")
                .register(meterRegistry);
    }

    public void registrado() {
        registrados.increment();
    }

    public void procesado() {
        procesados.increment();
    }

    public void fallido() {
        fallidos.increment();
    }
}
