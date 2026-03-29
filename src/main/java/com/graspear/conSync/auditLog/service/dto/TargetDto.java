package com.graspear.conSync.auditLog.service.dto;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for the target resource metadata. Null for LOGIN/LOGOUT/platform actions. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetDto {

  private String action;
  private String displayName;
  private Map<String, Object> extra;
}
