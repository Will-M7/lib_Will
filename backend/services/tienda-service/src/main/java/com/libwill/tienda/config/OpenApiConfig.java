package com.libwill.tienda.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI tiendaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LibWill - Tiendas")
                        .description("API de tiendas, terminales POS y zonas de cobertura")
                        .version("v1"));
    }
}
