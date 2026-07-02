package com.libwill.auth.config;

import com.libwill.auth.security.JwtProperties;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
  @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception { return c.getAuthenticationManager(); }

  @Bean SecurityFilterChain filterChain(
      HttpSecurity http,
      InternalApiKeyFilter internalApiKeyFilter,
      @org.springframework.beans.factory.annotation.Value("${libwill.security.swagger-public:true}") boolean swaggerPublic,
      @org.springframework.beans.factory.annotation.Value("${libwill.security.actuator-prometheus-public:false}") boolean actuatorPrometheusPublic
  ) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> {
          auth.requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/health", "/actuator/health").permitAll();
          auth.requestMatchers("/actuator/info").authenticated();
          if (actuatorPrometheusPublic) {
            auth.requestMatchers("/actuator/prometheus").permitAll();
          } else {
            auth.requestMatchers("/actuator/prometheus").hasRole("ADMIN");
          }
          if (swaggerPublic) {
            auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll();
          } else {
            auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").hasRole("ADMIN");
          }
          auth.requestMatchers("/api/auth/admin/**").hasRole("ADMIN")
              .requestMatchers("/api/auth/internal/**").hasAuthority("ROLE_INTERNAL")
              .requestMatchers(HttpMethod.POST, "/api/asistencias/entrada", "/api/asistencias/salida").hasRole("VENDEDOR")
              .requestMatchers(HttpMethod.GET, "/api/asistencias/mis-horas").hasRole("VENDEDOR")
              .requestMatchers(HttpMethod.GET, "/api/asistencias/tiendas/**").hasAnyRole("ADMIN", "ADMIN_TIENDA")
              .requestMatchers(HttpMethod.GET, "/api/clientes").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_INTERNAL")
              .requestMatchers(HttpMethod.GET, "/api/clientes/documento/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_INTERNAL")
              .requestMatchers(HttpMethod.GET, "/api/clientes/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_CLIENTE", "ROLE_INTERNAL")
              .requestMatchers(HttpMethod.POST, "/api/clientes/validar-documento").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE", "ROLE_INTERNAL")
              .requestMatchers(HttpMethod.POST, "/api/clientes/**").hasAnyRole("ADMIN", "VENDEDOR", "ADMIN_TIENDA")
              .requestMatchers(HttpMethod.PUT, "/api/clientes/**").hasAnyRole("ADMIN", "VENDEDOR", "ADMIN_TIENDA")
              .requestMatchers(HttpMethod.PATCH, "/api/clientes/**").hasAnyRole("ADMIN", "ADMIN_TIENDA")
              .anyRequest().authenticated();
        })
        .addFilterBefore(internalApiKeyFilter, BearerTokenAuthenticationFilter.class)
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
            jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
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
