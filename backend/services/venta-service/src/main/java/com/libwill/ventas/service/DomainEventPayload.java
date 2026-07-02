package com.libwill.ventas.service;

import java.util.LinkedHashMap;
import java.util.Map;

final class DomainEventPayload {
    private DomainEventPayload() {
    }

    static Map<String, Object> of(Object... values) {
        Map<String, Object> payload = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) {
            payload.put(String.valueOf(values[i]), values[i + 1]);
        }
        return payload;
    }
}
