package com.graspear.conSync.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/** Generic wrapper for all API responses. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, String message, T data, LocalDateTime timestamp) {

  /** 200 OK — data only. */
  public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<>(true, null, data, LocalDateTime.now());
  }

  /** 200 OK — message + data. */
  public static <T> ApiResponse<T> success(String message, T data) {
    return new ApiResponse<>(true, message, data, LocalDateTime.now());
  }

  /** 201 Created — message + data. */
  public static <T> ApiResponse<T> created(String message, T data) {
    return new ApiResponse<>(true, message, data, LocalDateTime.now());
  }

  /** Error response — no data payload. */
  public static <T> ApiResponse<T> error(String message) {
    return new ApiResponse<>(false, message, null, LocalDateTime.now());
  }
}
