package com.graspear.conSync.auditLog.service.impl;

import com.graspear.conSync.auditLog.repository.AuditLogRepository;
import com.graspear.conSync.auditLog.repository.entity.AuditLog;
import com.graspear.conSync.auditLog.service.AuditLogService;
import com.graspear.conSync.auditLog.service.mapper.AuditLogMapper;
import com.graspear.conSync.auditLog.service.model.AuditLogPage;
import com.graspear.conSync.auditLog.service.model.CreateAuditLogRequest;
import com.graspear.conSync.auditLog.service.model.FiltersData;
import com.graspear.conSync.auditLog.service.model.Pagination;
import com.graspear.conSync.auditLog.service.model.TargetOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

  private final AuditLogRepository auditLogRepository;
  private final AuditLogMapper auditLogMapper;
  private final MongoTemplate mongoTemplate;

  // ── create ────────────────────────────────────────────────────────────────

  @Override
  public com.graspear.conSync.auditLog.service.model.AuditLog create(
      CreateAuditLogRequest request) {
    String generatedUuid = "aud-" + UUID.randomUUID();
    log.info(
        "Creating audit log: generatedUuid={}, service={}, outcome={}",
        generatedUuid,
        request.getService(),
        request.getOutcome());

    AuditLog entity = auditLogMapper.toEntity(request);
    entity.setUuid(generatedUuid);
    entity.setCreatedAt(Instant.now());

    AuditLog saved = auditLogRepository.save(entity);

    log.info(
        "Audit log saved: id={}, uuid={}, actor={}",
        saved.get_id(),
        saved.getUuid(),
        saved.getActor() != null ? saved.getActor().getEmail() : "N/A");

    return auditLogMapper.toModel(saved);
  }

  // ── list ──────────────────────────────────────────────────────────────────

  @Override
  public AuditLogPage list(
      LocalDate fromDate, LocalDate toDate, String role, String target, int page, int size) {
    log.info(
        "Listing audit logs: fromDate={}, toDate={}, role={}, target={}, page={}, size={}",
        fromDate,
        toDate,
        role,
        target,
        page,
        size);

    Criteria criteria = buildDateRangeCriteria(fromDate, toDate);

    if (role != null && !role.isBlank()) {
      log.info("Applying role filter: actor.role={}", role);
      criteria = criteria.and("actor.role").is(role);
    }

    if (target != null && !target.isBlank()) {
      log.info("Applying target filter: target.action={}", target);
      criteria = criteria.and("target.action").is(target);
    }

    int skip = (page - 1) * size;
    Query query =
        new Query(criteria).with(Sort.by(Sort.Direction.DESC, "createdAt")).skip(skip).limit(size);

    List<AuditLog> entities = mongoTemplate.find(query, AuditLog.class);
    long total = mongoTemplate.count(new Query(criteria), AuditLog.class);
    int totalPages = (int) Math.ceil((double) total / size);

    List<com.graspear.conSync.auditLog.service.model.AuditLog> data =
        entities.stream().map(auditLogMapper::toModel).collect(Collectors.toList());

    Pagination pagination =
        new Pagination()
            .currentPage(page)
            .pageSize(size)
            .totalRecords(total)
            .totalPages(totalPages);

    log.info(
        "Audit log list fetched: totalRecords={}, totalPages={}, currentPage={}",
        total,
        totalPages,
        page);

    return new AuditLogPage().data(data).pagination(pagination);
  }

  // ── getFilters ────────────────────────────────────────────────────────────

  @Override
  public FiltersData getFilters(LocalDate fromDate, LocalDate toDate, String role) {
    log.info("Fetching audit log filters: fromDate={}, toDate={}, role={}", fromDate, toDate, role);

    Criteria criteria = buildDateRangeCriteria(fromDate, toDate);

    if (role != null && !role.isBlank()) {
      log.info("Scoping filter results to role={}", role);
      criteria = criteria.and("actor.role").is(role);
    }

    List<String> roles =
        mongoTemplate.findDistinct(new Query(criteria), "actor.role", AuditLog.class, String.class);

    List<TargetOption> targets = fetchDistinctTargets(criteria);

    if (roles.isEmpty()) {
      log.warn(
          "No audit logs found for range [{} – {}] — filter result will be empty",
          fromDate,
          toDate);
    }

    log.info(
        "Filters fetched: {} distinct role(s), {} distinct target(s)",
        roles.size(),
        targets.size());

    return new FiltersData().roles(roles).targets(targets);
  }

  // ── helpers ───────────────────────────────────────────────────────────────

  private Criteria buildDateRangeCriteria(LocalDate fromDate, LocalDate toDate) {
    Instant from = fromDate.atStartOfDay(ZoneOffset.UTC).toInstant();
    Instant to = toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    return Criteria.where("createdAt").gte(from).lt(to);
  }

  /**
   * Aggregates distinct (action, displayName) target pairs. Excludes documents where target.action
   * is null (e.g. LOGIN/LOGOUT). Uses $group to avoid N+1 lookups.
   */
  private List<TargetOption> fetchDistinctTargets(Criteria matchCriteria) {
    Aggregation aggregation =
        Aggregation.newAggregation(
            Aggregation.match(matchCriteria),
            Aggregation.match(Criteria.where("target.action").exists(true).ne(null)),
            Aggregation.group("target.action").first("target.displayName").as("displayName"),
            Aggregation.project("displayName").and("_id").as("action"));

    AggregationResults<TargetOption> results =
        mongoTemplate.aggregate(aggregation, "audit_logs", TargetOption.class);

    List<TargetOption> targets = new ArrayList<>(results.getMappedResults());
    log.info("Aggregation returned {} distinct target action(s)", targets.size());
    return targets;
  }
}
