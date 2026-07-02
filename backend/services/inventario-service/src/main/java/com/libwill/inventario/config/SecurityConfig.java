package com.libwill.inventario.config;

import com.libwill.inventario.security.JwtProperties;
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

@Configuration
@EnableMethodSecurity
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
                        auth.requestMatchers(HttpMethod.GET, "/api/reportes/inventario/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.GET, "/api/inventario/tiendas/*/productos", "/api/inventario/tiendas/*/productos/*/stock").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.GET, "/api/inventario/tiendas/*/productos/*/movimientos", "/api/inventario/movimientos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/inventario/tiendas/*/productos/*/ingresos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .requestMatchers(HttpMethod.POST, "/api/inventario/descontar").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.POST, "/api/inventario/reservar").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_CLIENTE")
                                .requestMatchers(HttpMethod.POST, "/api/inventario/confirmar-reserva").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR")
                                .requestMatchers(HttpMethod.POST, "/api/inventario/liberar-reserva", "/api/inventario/reponer").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA")
                                .anyRequest().authenticated();
                })
                .addFilterBefore(internal, org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter.class)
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
