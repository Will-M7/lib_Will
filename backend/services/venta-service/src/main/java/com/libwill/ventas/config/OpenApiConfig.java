package com.libwill.ventas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI ventaOpenApi() {
        return new OpenAPI().info(new Info().title("LibWill - Venta Service").version("v1").description("API para registrar ventas de LibWill"));
    }
}
