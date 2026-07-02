package com.libwill.ventas.service;

import com.libwill.ventas.client.DeliveryClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryIntegrationService {
    private final DeliveryClient client;
    private final OutboxService outbox;

    public void activarBestEffort(Long ventaId) {
        try {
            client.activar(ventaId);
            outbox.registrar("DELIVERY", ventaId, "DELIVERY_ACTIVADO", DomainEventPayload.of("ventaId", ventaId));
        } catch (RuntimeException e) {
            log.warn("Pago aprobado; no se pudo activar delivery de venta {}: {}", ventaId, e.getMessage());
        }
    }

    public void cancelarBestEffort(Long ventaId) {
        try {
            client.cancelar(ventaId);
        } catch (RuntimeException e) {
            log.warn("Pago rechazado; no se pudo cancelar delivery de venta {}: {}", ventaId, e.getMessage());
        }
    }
}
