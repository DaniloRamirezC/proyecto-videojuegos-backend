package com.retrogaming.service_autenticacion.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration 
public class OpenApiConfig {

    @Bean 
    public OpenAPI customOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                        .title("API Autenticación - Retrogaming Haven")
                        .version("1.0.0")
                        .description("Microservicio de Registro, inicio de sesión y gestión de usuarios")
                        .contact(new Contact()
                                .name("Equipo Retrogaming Haven")
                                .email("soporte@retrogaming.cl")))
                .servers(List.of(
                    new Server().url("http://localhost:8081").description("Servidor local")
                ))
                .components(new Components()
                    .addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .name("bearerAuth")
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"))); 
    }
}
