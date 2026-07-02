package com.libwill.auth.config;
import io.swagger.v3.oas.models.OpenAPI; import io.swagger.v3.oas.models.info.Info; import org.springframework.context.annotation.*;
@Configuration public class OpenApiConfig { @Bean OpenAPI openAPI(){ return new OpenAPI().info(new Info().title("LibWill - Auth Service").version("v1")); } }
