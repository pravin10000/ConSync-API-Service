package com.graspear.conSync.auditLog.service.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Distinct dropdown values for the audit log filter UI. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiltersDataDto {

  /** Distinct actor roles present in the requested date range. */
  private List<String> roles;

  /** Distinct target options. Use action as the filter param; show displayName in UI. */
  private List<TargetOptionDto> targets;
}
