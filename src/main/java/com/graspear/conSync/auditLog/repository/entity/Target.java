package com.graspear.conSync.auditLog.repository.entity;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Display metadata for the affected resource. Null for LOGIN, LOGOUT, and platform-level actions.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Target {

  /** HTTP method + path used as the filter key in dropdowns (e.g. /create, /patch). */
  private String action;

  /** Human-readable UI label (e.g. tenant, user, project). */
  private String displayName;

  /** Open key-value context for UI rendering. Max 10 keys, primitive values only. */
  private Map<String, Object> extra;
}
