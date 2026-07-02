package com.libwill.ventas.service;

import com.libwill.ventas.client.DeliveryClient;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DeliveryIntegrationServiceTest {
    @Test
    void aprobarNoFallaSiDeliveryNoResponde() {
        DeliveryClient client = mock(DeliveryClient.class);
        OutboxService outbox = mock(OutboxService.class);
        doThrow(new RuntimeException("caido")).when(client).activar(10L);

        assertThatCode(() -> new DeliveryIntegrationService(client, outbox).activarBestEffort(10L))
                .doesNotThrowAnyException();

        verify(outbox, never()).registrar(any(), any(), any(), any());
    }

    @Test
    void activarRegistraEventoOutboxSiDeliveryResponde() {
        DeliveryClient client = mock(DeliveryClient.class);
        OutboxService outbox = mock(OutboxService.class);

        new DeliveryIntegrationService(client, outbox).activarBestEffort(10L);

        verify(outbox).registrar(eq("DELIVERY"), eq(10L), eq("DELIVERY_ACTIVADO"), any());
    }

    @Test
    void rechazarNoFallaSiDeliveryNoResponde() {
        DeliveryClient client = mock(DeliveryClient.class);
        OutboxService outbox = mock(OutboxService.class);
        doThrow(new RuntimeException("caido")).when(client).cancelar(10L);

        assertThatCode(() -> new DeliveryIntegrationService(client, outbox).cancelarBestEffort(10L))
                .doesNotThrowAnyException();
    }
}
