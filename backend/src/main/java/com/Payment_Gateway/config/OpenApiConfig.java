package com.Payment_Gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        final String apiKeyHeaderName = "X-API-KEY";
        final String idempotencyKeyHeaderName = "Idempotency-Key";

        return new OpenAPI()
                .info(new Info()
                        .title("Payment Gateway API Documentation")
                        .version("1.0.0")
                        .description("Production-Quality Payment Gateway Backend REST API documentation built with Spring Boot 3, Spring Security, JWT Authentication, and Idempotency support.")
                        .contact(new Contact()
                                .name("Payment Gateway Support")
                                .email("support@paymentgateway.com")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .addSecurityItem(new SecurityRequirement().addList("apiKeyHeader"))
                .addSecurityItem(new SecurityRequirement().addList("idempotencyKeyHeader"))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT"))
                        .addSecuritySchemes("apiKeyHeader",
                                new SecurityScheme()
                                        .name(apiKeyHeaderName)
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER))
                        .addSecuritySchemes("idempotencyKeyHeader",
                                new SecurityScheme()
                                        .name(idempotencyKeyHeaderName)
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)));
    }
}
