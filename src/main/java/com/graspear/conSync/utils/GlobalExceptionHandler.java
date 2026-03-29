package com.graspear.conSync.utils;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;

/** Centralised exception handler for all REST controllers. */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

  private final HttpServletRequest request;

  /** 400 — Bean validation failures with per-field error details. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<ErrorResponse.FieldError> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(e -> new ErrorResponse.FieldError(e.getField(), e.getDefaultMessage()))
            .toList();
    return build(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
  }

  /** 400 — Constraint violation (path/query param validation). */
  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
    List<ErrorResponse.FieldError> fieldErrors =
        ex.getConstraintViolations().stream()
            .map(v -> new ErrorResponse.FieldError(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
    return build(HttpStatus.BAD_REQUEST, "Constraint violation", fieldErrors);
  }

  /** 400 — Malformed or unreadable JSON request body. */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
    Throwable cause = ex.getCause();

    // Standard type/format mismatch (plain enums, numbers, dates, etc.)
    if (cause instanceof InvalidFormatException ife) {
      String field = lastFieldName(ife);
      if (ife.getTargetType() != null && ife.getTargetType().isEnum()) {
        String accepted =
            Arrays.stream(ife.getTargetType().getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));
        return build(
            HttpStatus.BAD_REQUEST,
            String.format(
                "Invalid value '%s' for field '%s'. Accepted values: [%s]",
                ife.getValue(), field, accepted),
            null);
      }
      return build(
          HttpStatus.BAD_REQUEST,
          String.format("Invalid value '%s' for field '%s'", ife.getValue(), field),
          null);
    }

    // @JsonCreator factory method threw IllegalArgumentException (used by generated enums)
    if (cause instanceof ValueInstantiationException vie
        && vie.getCause() instanceof IllegalArgumentException iae) {
      String field = lastFieldName(vie);
      return build(
          HttpStatus.BAD_REQUEST,
          String.format("Invalid value for field '%s': %s", field, iae.getMessage()),
          null);
    }

    return build(HttpStatus.BAD_REQUEST, "Malformed request body", null);
  }

  private String lastFieldName(JsonMappingException ex) {
    var path = ex.getPath();
    if (path == null || path.isEmpty()) return "unknown";
    return path.get(path.size() - 1).getFieldName();
  }

  /** 400 — Required request parameter missing. */
  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponse> handleMissingParam(
      MissingServletRequestParameterException ex) {
    return build(
        HttpStatus.BAD_REQUEST, "Missing required parameter: " + ex.getParameterName(), null);
  }

  /** 400 — Required request header missing. */
  @ExceptionHandler(MissingRequestHeaderException.class)
  public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException ex) {
    return build(HttpStatus.BAD_REQUEST, "Missing required header: " + ex.getHeaderName(), null);
  }

  /** 400 — Method argument type mismatch (e.g. string passed for numeric path variable). */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    String expected =
        ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
    return build(
        HttpStatus.BAD_REQUEST,
        String.format("Parameter '%s' must be of type %s", ex.getName(), expected),
        null);
  }

  /** 400 — Multipart request error. */
  @ExceptionHandler(MultipartException.class)
  public ResponseEntity<ErrorResponse> handleMultipart(MultipartException ex) {
    return build(HttpStatus.BAD_REQUEST, "Invalid multipart request", null);
  }

  /** 404 — Resource not found. */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), null);
  }

  /** 404 — No handler mapped to the requested URL. */
  @ExceptionHandler(NoHandlerFoundException.class)
  public ResponseEntity<ErrorResponse> handleNoHandler(NoHandlerFoundException ex) {
    return build(
        HttpStatus.NOT_FOUND,
        "No endpoint: " + ex.getHttpMethod() + " " + ex.getRequestURL(),
        null);
  }

  /** 405 — HTTP method not supported. */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
      HttpRequestMethodNotSupportedException ex) {
    return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), null);
  }

  /** 409 — MongoDB duplicate key. */
  @ExceptionHandler(DuplicateKeyException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateKey(DuplicateKeyException ex) {
    log.warn("Duplicate key: {}", ex.getMessage());
    return build(HttpStatus.CONFLICT, "Record already exists", null);
  }

  /** 413 — Uploaded file exceeds configured size limit. */
  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
    return build(HttpStatus.PAYLOAD_TOO_LARGE, "File size exceeds the allowed limit", null);
  }

  /** 415 — Unsupported media type. */
  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
      HttpMediaTypeNotSupportedException ex) {
    return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage(), null);
  }

  /** 401 — Expired JWT token. */
  @ExceptionHandler(ExpiredJwtException.class)
  public ResponseEntity<ErrorResponse> handleExpiredJwt(ExpiredJwtException ex) {
    return build(HttpStatus.UNAUTHORIZED, "Token has expired", null);
  }

  /** 401 — Malformed JWT token. */
  @ExceptionHandler(MalformedJwtException.class)
  public ResponseEntity<ErrorResponse> handleMalformedJwt(MalformedJwtException ex) {
    return build(HttpStatus.UNAUTHORIZED, "Malformed token", null);
  }

  /** 401 — Invalid JWT signature. */
  @ExceptionHandler(SignatureException.class)
  public ResponseEntity<ErrorResponse> handleJwtSignature(SignatureException ex) {
    return build(HttpStatus.UNAUTHORIZED, "Invalid token signature", null);
  }

  /** 401 — Authentication failure. */
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
    return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
  }

  /** 403 — Access denied. */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
    return build(HttpStatus.FORBIDDEN, ex.getMessage(), null);
  }

  /** 422 — Application-level business logic error. */
  @ExceptionHandler(ConSyncException.class)
  public ResponseEntity<ErrorResponse> handleConSync(ConSyncException ex) {
    return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), null);
  }

  /** 503 — Database connectivity or query failure. */
  @ExceptionHandler(DataAccessException.class)
  public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException ex) {
    log.error("Database error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
    return build(HttpStatus.SERVICE_UNAVAILABLE, "Database error, please try again later", null);
  }

  /** 500 — Unhandled runtime exception. */
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ErrorResponse> handleRuntime(RuntimeException ex) {
    log.error("Unhandled RuntimeException at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null);
  }

  /** 500 — Unhandled checked exception. */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
    log.error("Unhandled Exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null);
  }

  private ResponseEntity<ErrorResponse> build(
      HttpStatus status, String message, List<ErrorResponse.FieldError> fieldErrors) {
    ErrorResponse body =
        new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI(),
            fieldErrors);
    return ResponseEntity.status(status).body(body);
  }
}
