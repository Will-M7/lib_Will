package com.libwill.catalogo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI catalogoProductosOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LibWill - Catalogo de Productos")
                        .version("v1")
                        .description("API para productos escolares, oficina, papeleria, productos editoriales, artefactos y categorias de LibWill"));
    }
}
