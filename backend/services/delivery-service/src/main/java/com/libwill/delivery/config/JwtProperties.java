package com.libwill.delivery.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="jwt") public record JwtProperties(String secret,String issuer) {}
