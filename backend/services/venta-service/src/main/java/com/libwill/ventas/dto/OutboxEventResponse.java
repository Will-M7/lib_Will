package com.libwill.ventas.dto;

import com.libwill.ventas.entity.OutboxStatus;
import java.time.LocalDateTime;

public record OutboxEventResponse(
        Long id,
        String eventId,
        String aggregateType,
        String aggregateId,
        String eventType,
        OutboxStatus status,
        Integer attempts,
        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime processedAt
) {}
