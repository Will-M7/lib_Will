package com.libwill.delivery.config;
import java.math.BigDecimal; import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="libwill.delivery") public record DeliveryProperties(BigDecimal tarifaBase,BigDecimal precioPorKm,BigDecimal precioMinimo,long expiracionMinutos) {}
