package com.graspear.conSync.auditLog.api;

import com.graspear.conSync.auditLog.service.AuditLogService;
import com.graspear.conSync.auditLog.service.api.AuditLogsApi;
import com.graspear.conSync.auditLog.service.model.ApiResponseAuditLog;
import com.graspear.conSync.auditLog.service.model.ApiResponseAuditLogPage;
import com.graspear.conSync.auditLog.service.model.ApiResponseFilters;
import com.graspear.conSync.auditLog.service.model.AuditLogPage;
import com.graspear.conSync.auditLog.service.model.CreateAuditLogRequest;
import com.graspear.conSync.auditLog.service.model.FiltersData;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller that implements the OpenAPI-generated {@link AuditLogsApi} interface.
 *
 * <p>All routing, validation annotations, and OpenAPI decorations are inherited from the generated
 * interface — this class only provides the implementation bodies.
 */
@Slf4j
@RestController
public class AuditLogServiceApi implements AuditLogsApi {

  private final AuditLogService auditLogService;

  public AuditLogServiceApi(AuditLogService auditLogService) {
    this.auditLogService = auditLogService;
  }

  // ── POST /audit-logs ──────────────────────────────────────────────────────

  @Override
  public ResponseEntity<ApiResponseAuditLog> createAuditLog(
      @Parameter(name = "CreateAuditLogRequest", description = "", required = true)
          @Valid
          @RequestBody
          CreateAuditLogRequest createAuditLogRequest) {
    log.info(
        "Received request to create audit log: uuid={}, service={}, outcome={}",
        createAuditLogRequest.getUuid(),
        createAuditLogRequest.getService(),
        createAuditLogRequest.getOutcome());

    com.graspear.conSync.auditLog.service.model.AuditLog created =
        auditLogService.create(createAuditLogRequest);

    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{uuid}")
            .buildAndExpand(created.getUuid())
            .toUri();

    ApiResponseAuditLog response =
        new ApiResponseAuditLog()
            .success(true)
            .message("Audit log recorded")
            .data(created)
            .timestamp(OffsetDateTime.now());

    log.info("Audit log created successfully: uuid={}", created.getUuid());
    return ResponseEntity.created(location).body(response);
  }

  // ── GET /audit-logs ───────────────────────────────────────────────────────

  @Override
//  @PreAuthorize("hasAnyAuthority('super_admin', 'admin')")
  public ResponseEntity<ApiResponseAuditLogPage> listAuditLogs(
      @NotNull
          @Parameter(
              name = "fromDate",
              description = "Start of date range (inclusive), date only",
              required = true,
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "fromDate", required = true)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fromDate,
      @NotNull
          @Parameter(
              name = "toDate",
              description = "End of date range (inclusive), date only",
              required = true,
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "toDate", required = true)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate toDate,
      @Parameter(
              name = "role",
              description = "Filter by actor role (maps to `actor.role` in DB)",
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "role", required = false)
          String role,
      @Parameter(
              name = "target",
              description = "Filter by target action/key (maps to `target.action` in DB)",
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "target", required = false)
          String target,
      @Min(1)
          @Parameter(name = "page", description = "1-based page number", in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "page", required = false, defaultValue = "1")
          Integer page,
      @Min(1)
          @Max(100)
          @Parameter(
              name = "size",
              description = "Number of records per page",
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "size", required = false, defaultValue = "10")
          Integer size) {
    log.info(
        "Received request to list audit logs: fromDate={}, toDate={}, role={}, target={},"
            + " page={}, size={}",
        fromDate,
        toDate,
        role,
        target,
        page,
        size);

    AuditLogPage result = auditLogService.list(fromDate, toDate, role, target, page, size);

    ApiResponseAuditLogPage response =
        new ApiResponseAuditLogPage().success(true).data(result).timestamp(OffsetDateTime.now());

    log.info(
        "Audit log list returned: {} record(s), page {}/{}",
        result.getData() != null ? result.getData().size() : 0,
        page,
        result.getPagination() != null ? result.getPagination().getTotalPages() : 0);

    return ResponseEntity.ok(response);
  }

  // ── GET /audit-logs/filters ───────────────────────────────────────────────

  @Override
  @PreAuthorize("hasAnyAuthority('super_admin', 'admin')")
  public ResponseEntity<ApiResponseFilters> getAuditLogFilters(
      @NotNull
          @Parameter(
              name = "fromDate",
              description = "Start of date range (inclusive), date only",
              required = true,
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "fromDate", required = true)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fromDate,
      @NotNull
          @Parameter(
              name = "toDate",
              description = "End of date range (inclusive), date only",
              required = true,
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "toDate", required = true)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate toDate,
      @Parameter(
              name = "role",
              description = "Optionally scope filter results to a specific role",
              in = ParameterIn.QUERY)
          @Valid
          @RequestParam(value = "role", required = false)
          String role) {
    log.info(
        "Received request to get audit log filters: fromDate={}, toDate={}, role={}",
        fromDate,
        toDate,
        role);

    FiltersData filters = auditLogService.getFilters(fromDate, toDate, role);

    ApiResponseFilters response =
        new ApiResponseFilters().success(true).data(filters).timestamp(OffsetDateTime.now());

    log.info(
        "Audit log filters returned: {} role(s), {} target(s)",
        filters.getRoles() != null ? filters.getRoles().size() : 0,
        filters.getTargets() != null ? filters.getTargets().size() : 0);

    return ResponseEntity.ok(response);
  }
}
