package com.libwill.ventas.service;

import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExpiracionReservasScheduler {

    private final VentaService ventaService;

    @Value("${libwill.ventas.reservas.scheduler-enabled:true}")
    private boolean schedulerEnabled;

    @Scheduled(
            fixedDelayString = "${libwill.ventas.reservas.fixed-delay-ms:300000}",
            initialDelayString = "${libwill.ventas.reservas.initial-delay-ms:60000}"
    )
    @SchedulerLock(
            name = "libwill-venta-expirar-reservas-vencidas",
            lockAtMostFor = "${libwill.ventas.reservas.lock-at-most-for:PT10M}",
            lockAtLeastFor = "${libwill.ventas.reservas.lock-at-least-for:PT30S}"
    )
    public void expirarReservasVencidas() {
        if (schedulerEnabled) {
            ventaService.expirarReservasVencidas();
        }
    }
}
