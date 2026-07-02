package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.ventas.dto.ReintentoCompensacionesResponse;
import java.lang.reflect.Method;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CompensacionPendienteSchedulerTest {
    @Mock
    private VentaService ventaService;

    @Test
    void reintentaCompensacionesCuandoSchedulerEstaHabilitado() {
        CompensacionPendienteScheduler scheduler = new CompensacionPendienteScheduler(ventaService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", true);
        when(ventaService.reintentarCompensacionesPendientesAutomatico())
                .thenReturn(new ReintentoCompensacionesResponse(1, 1, 1, 0, 0, 0));

        scheduler.reintentarCompensacionesPendientes();

        verify(ventaService).reintentarCompensacionesPendientesAutomatico();
    }

    @Test
    void noReintentaCompensacionesCuandoSchedulerEstaDeshabilitado() {
        CompensacionPendienteScheduler scheduler = new CompensacionPendienteScheduler(ventaService);
        ReflectionTestUtils.setField(scheduler, "schedulerEnabled", false);

        scheduler.reintentarCompensacionesPendientes();

        verify(ventaService, never()).reintentarCompensacionesPendientesAutomatico();
    }

    @Test
    void reintentarCompensacionesTieneLockDistribuidoConfigurado() throws NoSuchMethodException {
        Method method = CompensacionPendienteScheduler.class.getMethod("reintentarCompensacionesPendientes");

        SchedulerLock lock = method.getAnnotation(SchedulerLock.class);

        assertThat(lock).isNotNull();
        assertThat(lock.name()).isEqualTo("libwill-venta-reintentar-compensaciones-pendientes");
        assertThat(lock.lockAtMostFor()).isEqualTo("${libwill.ventas.compensaciones.lock-at-most-for:PT5M}");
        assertThat(lock.lockAtLeastFor()).isEqualTo("${libwill.ventas.compensaciones.lock-at-least-for:PT10S}");
    }
}
