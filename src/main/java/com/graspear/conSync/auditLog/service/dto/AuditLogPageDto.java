package com.graspear.conSync.auditLog.service.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Paginated audit log list — wraps data rows and pagination metadata. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogPageDto {

  private List<AuditLogDto> data;
  private PaginationDto pagination;
}
