package com.libwill.catalogo.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class FeignAuthPropagationConfig {
    private static final String CORRELATION_ID = "X-Correlation-Id";

    @Bean
    RequestInterceptor authorizationHeaderForwarder() {
        return template -> {
            if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
                return;
            }
            String authorization = attributes.getRequest().getHeader("Authorization");
            if (authorization != null && !authorization.isBlank()) {
                template.header("Authorization", authorization);
            }
            String correlationId = attributes.getRequest().getHeader(CORRELATION_ID);
            if (correlationId != null && !correlationId.isBlank()) {
                template.header(CORRELATION_ID, correlationId);
            }
        };
    }
}
