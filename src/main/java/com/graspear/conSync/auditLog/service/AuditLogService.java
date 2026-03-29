package com.graspear.conSync.auditLog.service;

import com.graspear.conSync.auditLog.service.model.AuditLogPage;
import com.graspear.conSync.auditLog.service.model.CreateAuditLogRequest;
import com.graspear.conSync.auditLog.service.model.FiltersData;
import java.time.LocalDate;

/** Business logic contract for audit log operations. */
public interface AuditLogService {

  /**
   * Persists a new, immutable audit log entry.
   *
   * @param request validated request body from POST /audit-logs
   * @return the saved log mapped to the generated response model
   */
  com.graspear.conSync.auditLog.service.model.AuditLog create(CreateAuditLogRequest request);

  /**
   * Returns a paginated, filtered list of audit log entries.
   *
   * <p>Filter order: date range → role → target → pagination.
   *
   * @param fromDate start of date range (inclusive)
   * @param toDate end of date range (inclusive)
   * @param role optional actor.role filter
   * @param target optional target.action filter
   * @param page 1-based page number
   * @param size records per page (1–100)
   */
  AuditLogPage list(
      LocalDate fromDate, LocalDate toDate, String role, String target, int page, int size);

  /**
   * Returns distinct filter values for dropdown population.
   *
   * @param fromDate start of date range (inclusive)
   * @param toDate end of date range (inclusive)
   * @param role optional role scope — narrows the distinct-value query
   */
  FiltersData getFilters(LocalDate fromDate, LocalDate toDate, String role);
}
