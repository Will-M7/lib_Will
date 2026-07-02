package com.libwill.ventas.service;

import com.libwill.ventas.dto.OutboxEventResponse;
import com.libwill.ventas.dto.OutboxProcessResponse;
import com.libwill.ventas.entity.OutboxEvent;
import com.libwill.ventas.entity.OutboxStatus;
import com.libwill.ventas.repository.OutboxEventRepository;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository outboxRepository;
    private final OutboxMetrics metrics;

    @Transactional
    public void registrar(String aggregateType, Object aggregateId, String eventType, Map<String, ?> payload) {
        OutboxEvent event = OutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .aggregateType(aggregateType)
                .aggregateId(String.valueOf(aggregateId))
                .eventType(eventType)
                .payload(toJson(payload))
                .status(OutboxStatus.PENDIENTE)
                .attempts(0)
                .createdAt(LocalDateTime.now())
                .build();
        outboxRepository.save(event);
        metrics.registrado();
    }

    @Transactional(readOnly = true)
    public Page<OutboxEventResponse> listar(Pageable pageable) {
        return outboxRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Transactional
    public OutboxProcessResponse procesarPendientes() {
        var pendientes = outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDIENTE);
        int procesados = 0;
        int fallidos = 0;
        for (OutboxEvent event : pendientes) {
            try {
                event.setAttempts(event.getAttempts() + 1);
                event.setStatus(OutboxStatus.PROCESADO);
                event.setProcessedAt(LocalDateTime.now());
                event.setErrorMessage(null);
                outboxRepository.save(event);
                metrics.procesado();
                procesados++;
            } catch (RuntimeException ex) {
                event.setAttempts(event.getAttempts() + 1);
                event.setStatus(OutboxStatus.FALLIDO);
                event.setErrorMessage(limitar(ex.getMessage(), 500));
                outboxRepository.save(event);
                metrics.fallido();
                fallidos++;
            }
        }
        return new OutboxProcessResponse(pendientes.size(), procesados, fallidos);
    }

    private OutboxEventResponse toResponse(OutboxEvent event) {
        return new OutboxEventResponse(
                event.getId(),
                event.getEventId(),
                event.getAggregateType(),
                event.getAggregateId(),
                event.getEventType(),
                event.getStatus(),
                event.getAttempts(),
                event.getErrorMessage(),
                event.getCreatedAt(),
                event.getProcessedAt()
        );
    }

    private String toJson(Map<String, ?> payload) {
        StringBuilder out = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, ?> entry : payload.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('"').append(escape(entry.getKey())).append('"').append(':');
            Object value = entry.getValue();
            if (value == null) {
                out.append("null");
            } else {
                out.append('"').append(escape(String.valueOf(value))).append('"');
            }
        }
        return out.append('}').toString();
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String limitar(String valor, int max) {
        if (valor == null || valor.length() <= max) {
            return valor;
        }
        return valor.substring(0, max);
    }
}
