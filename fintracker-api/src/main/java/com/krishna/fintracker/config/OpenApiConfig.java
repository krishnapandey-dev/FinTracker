package com.krishna.fintracker.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * OpenAPI / Swagger configuration for FinTracker API documentation.
 * Also enables JPA auditing for automatic createdAt/updatedAt timestamps.
 */
@Configuration
@EnableJpaAuditing
@OpenAPIDefinition(
    info = @Info(
        title = "FinTracker API",
        version = "1.0.0",
        description = "REST API for the FinTracker personal finance management application. " +
                      "Provides endpoints for transaction management, budgeting, categories, and financial analytics.",
        contact = @Contact(name = "Krishna Pandey"),
        license = @License(name = "MIT License", url = "https://opensource.org/licenses/MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local development server"),
        @Server(url = "https://api.fintracker.io", description = "Production server")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // JPA Auditing is enabled here to co-locate infra concerns
}
