package com.libwill.ventas.config;

import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class FeignAuthRelayConfig {
    @Value("${internal.api-key:libwill-internal-dev}")
    private String internalApiKey;

    @Bean
    RequestInterceptor authorizationHeaderRelay() {
        return template -> {
            template.header("X-Internal-Api-Key", internalApiKey);
            String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
            if (correlationId != null && !correlationId.isBlank()) {
                template.header(CorrelationIdFilter.HEADER, correlationId);
            }
        };
    }
}
