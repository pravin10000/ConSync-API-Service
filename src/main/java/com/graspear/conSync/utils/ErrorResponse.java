package com.graspear.conSync.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/** Structured error payload returned by the global exception handler. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    List<FieldError> fieldErrors) {

  /** Represents a single field-level validation error. */
  public record FieldError(String field, String message) {}
}
