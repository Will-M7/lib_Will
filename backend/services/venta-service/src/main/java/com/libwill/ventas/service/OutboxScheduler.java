package com.libwill.ventas.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {
    private final OutboxService outboxService;

    @Value("${libwill.ventas.outbox.scheduler-enabled:true}")
    private boolean schedulerEnabled;

    @Scheduled(
            fixedDelayString = "${libwill.ventas.outbox.fixed-delay-ms:60000}",
            initialDelayString = "${libwill.ventas.outbox.initial-delay-ms:30000}"
    )
    @SchedulerLock(
            name = "libwill-venta-outbox-procesar-pendientes",
            lockAtMostFor = "${libwill.ventas.outbox.lock-at-most-for:PT5M}",
            lockAtLeastFor = "${libwill.ventas.outbox.lock-at-least-for:PT5S}"
    )
    public void procesarPendientes() {
        if (!schedulerEnabled) {
            return;
        }
        var resultado = outboxService.procesarPendientes();
        if (resultado.procesados() > 0 || resultado.fallidos() > 0) {
            log.info("Outbox procesado pendientes={} procesados={} fallidos={}",
                    resultado.pendientes(),
                    resultado.procesados(),
                    resultado.fallidos());
        }
    }
}
