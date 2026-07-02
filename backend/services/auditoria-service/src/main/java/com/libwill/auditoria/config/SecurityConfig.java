package com.libwill.auditoria.config;

import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            InternalApiKeyFilter internal,
            @org.springframework.beans.factory.annotation.Value("${libwill.security.swagger-public:true}") boolean swaggerPublic,
            @org.springframework.beans.factory.annotation.Value("${libwill.security.actuator-prometheus-public:false}") boolean prometheusPublic
    ) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                        auth.requestMatchers("/actuator/health").permitAll();
                        auth.requestMatchers("/actuator/info").authenticated();
                        if (prometheusPublic) {
                                auth.requestMatchers("/actuator/prometheus").permitAll();
                        } else {
                                auth.requestMatchers("/actuator/prometheus").hasAuthority("ROLE_ADMIN");
                        }
                        if (swaggerPublic) {
                                auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll();
                        } else {
                                auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").hasAuthority("ROLE_ADMIN");
                        }
                        auth.requestMatchers(HttpMethod.POST, "/api/auditoria/eventos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE", "ROLE_INTERNAL")
                                .requestMatchers(HttpMethod.GET, "/api/auditoria/**").hasAuthority("ROLE_ADMIN")
                                .anyRequest().authenticated();
                })
                .addFilterBefore(internal, BearerTokenAuthenticationFilter.class)
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties jwtProperties) {
        byte[] keyBytes = jwtProperties.secret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(jwtProperties.issuer()));
        return decoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
}
