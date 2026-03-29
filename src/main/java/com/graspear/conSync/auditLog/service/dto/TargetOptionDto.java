package com.graspear.conSync.auditLog.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A single target dropdown option returned by the filters endpoint. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TargetOptionDto {

  /** Filter key stored in DB (target.action) — pass this as the `target` query param. */
  private String action;

  /** Human-readable label shown in the dropdown. */
  private String displayName;
}
