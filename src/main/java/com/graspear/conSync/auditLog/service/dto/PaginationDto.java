package com.graspear.conSync.auditLog.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Pagination metadata attached to list responses. Page numbers are 1-based. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginationDto {

  private int currentPage;
  private int pageSize;
  private long totalRecords;
  private int totalPages;
}
