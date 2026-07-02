package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Method;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ExpiracionReservasSchedulerTest {

    @Mock
    private VentaService ventaService;

    @Test
    void expirarReservasVencidasLlamaServicioCuandoSchedulerEstaHabilitado() {
        ExpiracionReservasScheduler scheduler = new ExpiracionReservasScheduler(ventaService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", true);

        scheduler.expirarReservasVencidas();

        verify(ventaService).expirarReservasVencidas();
    }

    @Test
    void expirarReservasVencidasNoLlamaServicioCuandoSchedulerEstaDeshabilitado() {
        ExpiracionReservasScheduler scheduler = new ExpiracionReservasScheduler(ventaService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", false);

        scheduler.expirarReservasVencidas();

        verify(ventaService, never()).expirarReservasVencidas();
    }

    @Test
    void expirarReservasVencidasTieneLockDistribuidoConfigurado() throws NoSuchMethodException {
        Method method = ExpiracionReservasScheduler.class.getMethod("expirarReservasVencidas");

        SchedulerLock lock = method.getAnnotation(SchedulerLock.class);

        assertThat(lock).isNotNull();
        assertThat(lock.name()).isEqualTo("libwill-venta-expirar-reservas-vencidas");
        assertThat(lock.lockAtMostFor()).isEqualTo("${libwill.ventas.reservas.lock-at-most-for:PT10M}");
        assertThat(lock.lockAtLeastFor()).isEqualTo("${libwill.ventas.reservas.lock-at-least-for:PT30S}");
    }
}
