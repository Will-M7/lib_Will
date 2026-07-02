package com.upeu.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityWebFilterChain springSecurityFilterChain(
            ServerHttpSecurity http,
            @Value("${libwill.security.public-catalog-routes:false}") boolean publicCatalogRoutes,
            @Value("${libwill.security.public-client-routes:false}") boolean publicClientRoutes,
            @Value("${libwill.security.public-inventory-routes:false}") boolean publicInventoryRoutes,
            @Value("${libwill.security.public-sale-routes:false}") boolean publicSaleRoutes,
            @Value("${libwill.security.swagger-public:false}") boolean swaggerPublic,
            @Value("${libwill.security.actuator-prometheus-public:false}") boolean actuatorPrometheusPublic
    ) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(exchange -> {
                    exchange.pathMatchers("/actuator/health").permitAll();
                    exchange.pathMatchers("/actuator/info").authenticated();
                    if (actuatorPrometheusPublic) {
                        exchange.pathMatchers("/actuator/prometheus").permitAll();
                    } else {
                        exchange.pathMatchers("/actuator/prometheus").hasAuthority("ROLE_ADMIN");
                    }
                    exchange.pathMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll();
                    exchange.pathMatchers("/api/auth/health").permitAll();
                    String[] swaggerRoutes = {
                            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                            "/auth-service/swagger-ui/**", "/auth-service/v3/api-docs/**",
                            "/catalogo-service/swagger-ui/**", "/catalogo-service/v3/api-docs/**",
                            "/inventario-service/swagger-ui/**", "/inventario-service/v3/api-docs/**",
                            "/venta-service/swagger-ui/**", "/venta-service/v3/api-docs/**",
                            "/tienda-service/swagger-ui/**", "/tienda-service/v3/api-docs/**",
                            "/auditoria-service/swagger-ui/**", "/auditoria-service/v3/api-docs/**",
                            "/delivery-service/swagger-ui/**", "/delivery-service/v3/api-docs/**"
                    };
                    if (swaggerPublic) {
                        exchange.pathMatchers(swaggerRoutes).permitAll();
                    } else {
                        exchange.pathMatchers(swaggerRoutes).hasAuthority("ROLE_ADMIN");
                    }
                    exchange.pathMatchers(HttpMethod.GET, "/api/productos/publicos", "/api/productos/publicos/*").permitAll();
                    exchange.pathMatchers(HttpMethod.POST, "/api/ventas/online/rapida").permitAll();
                    exchange.pathMatchers(HttpMethod.GET, "/api/ventas/online/rapida/*").permitAll();
                    exchange.pathMatchers(HttpMethod.POST, "/api/pagos/online/rapida/**").permitAll();
                    if (publicClientRoutes) {
                        exchange.pathMatchers(HttpMethod.POST, "/api/clientes/validar-documento").permitAll();
                    }
                    if (publicInventoryRoutes) {
                        exchange.pathMatchers(HttpMethod.GET, "/api/inventario/tiendas/*/productos/*/stock").permitAll();
                    }
                    exchange.pathMatchers(HttpMethod.OPTIONS).permitAll();
                    exchange.pathMatchers("/api/auth/admin/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers("/api/auth/me").authenticated();
                    exchange.pathMatchers(HttpMethod.GET, "/api/clientes").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.GET, "/api/clientes/documento/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.GET, "/api/clientes/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/clientes/validar-documento").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/clientes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.PUT, "/api/clientes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/clientes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.GET, "/api/productos/**", "/api/categorias/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/productos/**", "/api/categorias/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.PUT, "/api/productos/**", "/api/categorias/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.DELETE, "/api/productos/**", "/api/categorias/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.GET, "/api/tiendas/*/zonas/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/tiendas/*/zonas/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.DELETE, "/api/tiendas/*/zonas/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.GET, "/api/tiendas/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.POST, "/api/tiendas/*/terminales/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/tiendas/*/terminales/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.POST, "/api/tiendas").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.PUT, "/api/tiendas/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/tiendas/*/online", "/api/tiendas/*/offline").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/tiendas/*/estado").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.GET, "/api/inventario/tiendas/*/productos/*/stock").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.GET, "/api/inventario/tiendas/*/productos/*/movimientos", "/api/inventario/movimientos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.POST, "/api/inventario/tiendas/*/productos/*/ingresos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.POST, "/api/inventario/descontar").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.POST, "/api/inventario/reservar").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/inventario/liberar-reserva", "/api/inventario/confirmar-reserva", "/api/inventario/reponer").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.GET, "/api/ventas").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.GET, "/api/ventas/*", "/api/ventas/*/detalle").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/ventas").hasAnyAuthority("ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/ventas/*/confirmar-pago").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/ventas/*/anular").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/ventas/*/expirar-reserva").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.POST, "/api/ventas/expirar-reservas-vencidas").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA");
                    exchange.pathMatchers(HttpMethod.POST, "/api/pagos/ventas/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.POST, "/api/pagos/*/comprobante").hasAnyAuthority("ROLE_ADMIN", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.GET, "/api/pagos/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/pagos/*/aprobar", "/api/pagos/*/rechazar").hasAuthority("ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.POST, "/api/comprobantes/ventas/*").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.GET, "/api/comprobantes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.PATCH, "/api/comprobantes/*/anular").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers(HttpMethod.GET, "/api/reportes/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR");
                    exchange.pathMatchers("/api/delivery/admin/**").hasAuthority("ROLE_ADMIN");
                    exchange.pathMatchers(HttpMethod.POST, "/api/delivery/repartidores/solicitudes").hasAuthority("ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.GET, "/api/delivery/repartidores/solicitudes/mia").hasAnyAuthority("ROLE_CLIENTE", "ROLE_REPARTIDOR");
                    exchange.pathMatchers("/api/delivery/repartidor/**").hasAuthority("ROLE_REPARTIDOR");
                    exchange.pathMatchers("/api/delivery/**").authenticated();
                    exchange.pathMatchers(HttpMethod.POST, "/api/auditoria/eventos").hasAnyAuthority("ROLE_ADMIN", "ROLE_ADMIN_TIENDA", "ROLE_VENDEDOR", "ROLE_CLIENTE");
                    exchange.pathMatchers(HttpMethod.GET, "/api/auditoria/**").hasAuthority("ROLE_ADMIN");
                    exchange.anyExchange().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    @Bean
    NimbusReactiveJwtDecoder jwtDecoder(JwtProperties jwtProperties) {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder.withSecretKey(secretKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(jwtProperties.getIssuer()));
        return decoder;
    }

    @Bean
    ReactiveJwtAuthenticationConverterAdapter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);

        return new ReactiveJwtAuthenticationConverterAdapter(jwtAuthenticationConverter);
    }
}
