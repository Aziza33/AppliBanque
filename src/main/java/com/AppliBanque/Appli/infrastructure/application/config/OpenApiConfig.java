package com.AppliBanque.Appli.infrastructure.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                // ========================================
                // 1. INFORMATIONS SUR NOTRE API
                // ========================================

                .info(new Info()
                        .title("API AppliBanque")
                        .version("1.0.0")
                        .description(
                                "API REST de gestion des clients " +
                                        "et des comptes bancaires, " +
                                        "sécurisée par Spring Security et JWT."
                        ))

                // ========================================
                // 2. CONFIGURATION JWT - TP6
                // ========================================

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Saisir le token JWT obtenu lors de la connexion"
                                        )
                        ));
    }
}