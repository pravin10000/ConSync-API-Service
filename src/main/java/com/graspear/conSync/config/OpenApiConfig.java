package com.graspear.conSync.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI / Swagger configuration for ConSync. */
@OpenAPIDefinition(
    info =
        @Info(
            title = "ConSync API",
            version = "1.0.0",
            description = "ConSync Backend Platform",
            contact = @Contact(name = "Graspear", url = "https://graspear.com")))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
@Configuration
public class OpenApiConfig {

  /** Actuator endpoints group. */
  @Bean
  public GroupedOpenApi actuatorApi() {
    return GroupedOpenApi.builder().group("actuator").pathsToMatch("/actuator/**").build();
  }

  // TODO: Add GroupedOpenApi beans here as domain modules are built.
  //       Example: @Bean public GroupedOpenApi userApi() { ... pathsToMatch("/users/**") ... }
}
