package com.libwill.tienda.config;

import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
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
public class SecurityConfig {
    @Bean
    SecurityFilterChain chain(
            HttpSecurity http,
            InternalApiKeyFilter internal,
            @Value("${libwill.security.swagger-public:true}") boolean swaggerPublic,
            @Value("${libwill.security.actuator-prometheus-public:false}") boolean prometheusPublic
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
                    auth.requestMatchers(HttpMethod.POST, "/api/tiendas").hasAuthority("ROLE_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/tiendas/**").hasAuthority("ROLE_ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/tiendas/**").hasAuthority("ROLE_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/tiendas/*/terminales/**").hasAuthority("ROLE_ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/tiendas/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_INTERNAL")
                            .anyRequest().hasAuthority("ROLE_ADMIN");
                })
                .addFilterBefore(internal, BearerTokenAuthenticationFilter.class)
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(conv())))
                .build();
    }

    @Bean
    JwtDecoder decoder(@Value("${jwt.secret}") String secret, @Value("${jwt.issuer}") String issuer) {
        var decoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(
                secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256")).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }

    @Bean
    JwtAuthenticationConverter conv() {
        var grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return converter;
    }
}
