package com.carrental.customer.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentation Swagger / OpenAPI.
 * UI : http://localhost:<port>/swagger-ui.html  (ou agrégée sur la gateway : http://localhost:8888/swagger-ui.html)
 * Bouton "Authorize" : coller le JWT obtenu via POST /auth/login.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI openAPI(@Value("${openapi.server-url:http://localhost:8888}") String serverUrl) {
        return new OpenAPI()
                .info(new Info()
                        .title("customer-service API")
                        .description("Gestion des clients, permis de conduire et éligibilité")
                        .version("1.0.0"))
                // Les requêtes "Try it out" passent par la gateway
                .addServersItem(new Server().url(serverUrl).description("API Gateway"))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
