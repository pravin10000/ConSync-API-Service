package com.graspear.conSync.auditLog.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Denormalised snapshot of who performed the action. Never joined — values are frozen at write
 * time.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Actor {

  private String userId;
  private String email;
  private ActorRole role;
  private String ipAddress;
  private String userAgent;
  private String sessionId;
}
