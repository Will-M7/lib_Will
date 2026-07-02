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
public class CompensacionPendienteScheduler {
    private final VentaService ventaService;

    @Value("${libwill.ventas.compensaciones.scheduler-enabled:true}")
    private boolean schedulerEnabled;

    @Scheduled(
            fixedDelayString = "${libwill.ventas.compensaciones.fixed-delay-ms:120000}",
            initialDelayString = "${libwill.ventas.compensaciones.initial-delay-ms:45000}"
    )
    @SchedulerLock(
            name = "libwill-venta-reintentar-compensaciones-pendientes",
            lockAtMostFor = "${libwill.ventas.compensaciones.lock-at-most-for:PT5M}",
            lockAtLeastFor = "${libwill.ventas.compensaciones.lock-at-least-for:PT10S}"
    )
    public void reintentarCompensacionesPendientes() {
        if (!schedulerEnabled) {
            return;
        }
        var resultado = ventaService.reintentarCompensacionesPendientesAutomatico();
        if (resultado.reintentadas() > 0 || resultado.fallidas() > 0) {
            log.info("Scheduler compensaciones reintentadas={} resueltas={} fallidas={} omitidasBackoff={} omitidasMaxIntentos={}",
                    resultado.reintentadas(),
                    resultado.resueltas(),
                    resultado.fallidas(),
                    resultado.omitidasPorBackoff(),
                    resultado.omitidasPorMaxIntentos());
        }
    }
}
