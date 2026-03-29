package com.graspear.conSync.auditLog.service.dto;

import com.graspear.conSync.auditLog.repository.entity.ActorRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for the actor (who performed the action). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActorDto {

  @NotBlank(message = "actor.userId is required")
  private String userId;

  @NotBlank(message = "actor.email is required")
  @Email(message = "actor.email must be a valid email address")
  private String email;

  @NotNull(message = "actor.role is required")
  private ActorRole role;

  private String ipAddress;
  private String userAgent;
  private String sessionId;
}
