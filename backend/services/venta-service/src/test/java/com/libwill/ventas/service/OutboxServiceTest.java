package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.ventas.entity.OutboxEvent;
import com.libwill.ventas.entity.OutboxStatus;
import com.libwill.ventas.repository.OutboxEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxServiceTest {
    @Mock OutboxEventRepository outboxRepository;
    @Mock OutboxMetrics metrics;

    private OutboxService service;

    @BeforeEach
    void setUp() {
        service = new OutboxService(outboxRepository, metrics);
    }

    @Test
    void registraEventoPendiente() {
        when(outboxRepository.save(any(OutboxEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.registrar("VENTA", 10L, "VENTA_CREADA", Map.of("ventaId", 10L));

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxRepository).save(captor.capture());
        assertThat(captor.getValue().getEventId()).isNotBlank();
        assertThat(captor.getValue().getAggregateType()).isEqualTo("VENTA");
        assertThat(captor.getValue().getAggregateId()).isEqualTo("10");
        assertThat(captor.getValue().getEventType()).isEqualTo("VENTA_CREADA");
        assertThat(captor.getValue().getStatus()).isEqualTo(OutboxStatus.PENDIENTE);
        assertThat(captor.getValue().getPayload()).contains("\"ventaId\":\"10\"");
        verify(metrics).registrado();
    }

    @Test
    void procesaPendientesMarcandolosComoProcesados() {
        OutboxEvent event = OutboxEvent.builder()
                .id(1L)
                .eventId("evt-1")
                .aggregateType("VENTA")
                .aggregateId("10")
                .eventType("VENTA_CREADA")
                .payload("{}")
                .status(OutboxStatus.PENDIENTE)
                .attempts(0)
                .createdAt(LocalDateTime.now())
                .build();
        when(outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDIENTE)).thenReturn(List.of(event));
        when(outboxRepository.save(any(OutboxEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.procesarPendientes();

        assertThat(response.pendientes()).isEqualTo(1);
        assertThat(response.procesados()).isEqualTo(1);
        assertThat(response.fallidos()).isZero();
        assertThat(event.getStatus()).isEqualTo(OutboxStatus.PROCESADO);
        assertThat(event.getAttempts()).isEqualTo(1);
        assertThat(event.getProcessedAt()).isNotNull();
        verify(metrics).procesado();
    }
}
