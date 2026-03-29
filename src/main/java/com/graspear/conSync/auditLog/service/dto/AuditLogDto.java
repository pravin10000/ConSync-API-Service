package com.graspear.conSync.auditLog.service.dto;

import com.graspear.conSync.auditLog.repository.entity.Outcome;
import com.graspear.conSync.auditLog.repository.entity.ServiceName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO used as the request body for POST /audit-logs and as the response body for both POST and GET.
 * Validation annotations enforce the contract from the OpenAPI specification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDto {

  /** Server-generated on create (aud- + UUID v4). Not accepted from the client. */
  private String uuid;

  private String tenantId;

  @NotNull(message = "actor is required")
  @Valid
  private ActorDto actor;

  /** Null for LOGIN, LOGOUT, and platform-level actions. */
  private TargetDto target;

  @NotNull(message = "outcome is required")
  private Outcome outcome;

  @Size(max = 1000, message = "errorMessage must not exceed 1000 characters")
  private String errorMessage;

  @NotNull(message = "createdAt is required")
  private Instant createdAt;

  @NotNull(message = "service is required")
  private ServiceName service;

  @NotNull(message = "servicePort is required")
  @Min(value = 3001, message = "servicePort must be >= 3001")
  @Max(value = 3013, message = "servicePort must be <= 3013")
  private Integer servicePort;
}
