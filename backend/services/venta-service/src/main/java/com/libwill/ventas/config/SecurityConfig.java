package com.libwill.ventas.config;

import com.libwill.ventas.security.JwtProperties;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            InternalApiKeyFilter internalApiKeyFilter,
            @org.springframework.beans.factory.annotation.Value("${libwill.security.swagger-public:true}") boolean swaggerPublic,
            @org.springframework.beans.factory.annotation.Value("${libwill.security.actuator-prometheus-public:false}") boolean actuatorPrometheusPublic
    ) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                        auth.requestMatchers("/actuator/health").permitAll();
                        auth.requestMatchers("/actuator/info").authenticated();
                        if (actuatorPrometheusPublic) {
                                auth.requestMatchers("/actuator/prometheus").permitAll();
                        } else {
                                auth.requestMatchers("/actuator/prometheus").hasAuthority("ROLE_ADMIN");
                        }
                        if (swaggerPublic) {
                                auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll();
                        } else {
                                auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").hasAuthority("ROLE_ADMIN");
                        }
                        auth.requestMatchers("/api/ventas/internal/**").hasAuthority("ROLE_INTERNAL")
                                .requestMatchers(HttpMethod.POST, "/api/ventas/online/rapida").permitAll()
                                .requestMatchers(HttpMethod.GET, "/api/ventas/online/rapida/*").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/pagos/online/rapida/**").permitAll()
                                .requestMatchers(HttpMethod.GET, "/api/ventas").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.GET, "/api/ventas/*", "/api/ventas/*/detalle").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.POST, "/api/ventas").hasAnyAuthority("ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.PATCH, "/api/ventas/*/confirmar-pago").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.PATCH, "/api/ventas/*/anular").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.PATCH, "/api/ventas/*/expirar-reserva").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.GET, "/api/ventas/compensaciones-pendientes").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.GET, "/api/ventas/operaciones/estado").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.GET, "/api/ventas/outbox").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/ventas/outbox/procesar-pendientes").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/ventas/compensaciones-pendientes/reintentar-elegibles").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/ventas/compensaciones-pendientes/*/reintentar").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/ventas/expirar-reservas-vencidas").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/pagos/ventas/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.POST, "/api/pagos/*/comprobante").hasAnyAuthority("ROLE_ADMIN", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.GET, "/api/pagos/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.PATCH, "/api/pagos/*/aprobar", "/api/pagos/*/rechazar").hasAuthority("ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.POST, "/api/comprobantes/ventas/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.GET, "/api/comprobantes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.PATCH, "/api/comprobantes/*/anular").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.GET, "/api/reportes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .anyRequest().authenticated();
                })
                .addFilterBefore(internalApiKeyFilter, BearerTokenAuthenticationFilter.class)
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

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return authenticationConverter;
    }
}
