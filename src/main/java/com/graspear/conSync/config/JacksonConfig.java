package com.graspear.conSync.config;

import org.openapitools.jackson.nullable.JsonNullableModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson configuration.
 *
 * <p>Registers {@link JsonNullableModule} so Jackson can serialize/deserialize {@code
 * JsonNullable<T>} fields used in OpenAPI-generated models. Without this bean, any request body
 * containing those fields throws: "Type definition error: [simple type, class JsonNullable]"
 */
@Configuration
public class JacksonConfig {

  @Bean
  public JsonNullableModule jsonNullableModule() {
    return new JsonNullableModule();
  }
}
