package com.libwill.inventario.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignInternalApiKeyConfig {
    private static final String CORRELATION_ID = "X-Correlation-Id";

    @Value("${internal.api-key:libwill-internal-dev}")
    private String internalApiKey;

    @Bean
    RequestInterceptor internalApiKeyForwarder() {
        return template -> {
            template.header("X-Internal-Api-Key", internalApiKey);
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String correlationId = attributes.getRequest().getHeader(CORRELATION_ID);
                if (correlationId != null && !correlationId.isBlank()) {
                    template.header(CORRELATION_ID, correlationId);
                }
            }
        };
    }
}
