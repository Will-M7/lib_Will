package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.ventas.dto.OutboxProcessResponse;
import java.lang.reflect.Method;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OutboxSchedulerTest {
    @Mock OutboxService outboxService;

    @Test
    void procesaPendientesCuandoSchedulerEstaHabilitado() {
        OutboxScheduler scheduler = new OutboxScheduler(outboxService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", true);
        when(outboxService.procesarPendientes()).thenReturn(new OutboxProcessResponse(1, 1, 0));

        scheduler.procesarPendientes();

        verify(outboxService).procesarPendientes();
    }

    @Test
    void noProcesaPendientesCuandoSchedulerEstaDeshabilitado() {
        OutboxScheduler scheduler = new OutboxScheduler(outboxService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", false);

        scheduler.procesarPendientes();

        verify(outboxService, never()).procesarPendientes();
    }

    @Test
    void schedulerTieneLockDistribuidoConfigurado() throws NoSuchMethodException {
        Method method = OutboxScheduler.class.getMethod("procesarPendientes");

        SchedulerLock lock = method.getAnnotation(SchedulerLock.class);

        assertThat(lock).isNotNull();
        assertThat(lock.name()).isEqualTo("libwill-venta-outbox-procesar-pendientes");
        assertThat(lock.lockAtMostFor()).isEqualTo("${libwill.ventas.outbox.lock-at-most-for:PT5M}");
        assertThat(lock.lockAtLeastFor()).isEqualTo("${libwill.ventas.outbox.lock-at-least-for:PT5S}");
    }
}
