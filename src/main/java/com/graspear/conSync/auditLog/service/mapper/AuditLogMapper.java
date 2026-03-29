package com.graspear.conSync.auditLog.service.mapper;

import com.graspear.conSync.auditLog.repository.entity.AuditLog;
import com.graspear.conSync.auditLog.service.model.CreateAuditLogRequest;
import com.graspear.conSync.utils.mapper.DateMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * MapStruct mapper bridging the generated OpenAPI models (service.model) and the MongoDB entity
 * layer (repository.entity).
 *
 * <p>Challenges handled here:
 *
 * <ul>
 *   <li>Generated models use {@code JsonNullable<T>} for nullable fields — unwrapped/wrapped via
 *       expressions.
 *   <li>Generated enums are UPPER_SNAKE_CASE with a string value; entity enums are lowercase names
 *       — converted via {@code getValue()} / {@code fromValue()} helpers.
 *   <li>{@code createdAt} is {@code OffsetDateTime} in generated models and {@code Instant} in the
 *       entity.
 *   <li>Entity {@code _id} field is ignored on create (MongoDB assigns it).
 * </ul>
 */
@Mapper(componentModel = "spring", uses = DateMapper.class)
public abstract class AuditLogMapper {

  // ── CreateAuditLogRequest (generated) → entity.AuditLog ──────────────────

  @Mapping(target = "_id", ignore = true)
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "tenantId", expression = "java(req.getTenantId().orElse(null))")
  @Mapping(target = "errorMessage", expression = "java(req.getErrorMessage().orElse(null))")
  @Mapping(
      target = "target",
      expression =
          "java(req.getTarget().isPresent() ? toTargetEntity(req.getTarget().get()) : null)")
  @Mapping(target = "actor", expression = "java(toActorEntity(req.getActor()))")
  @Mapping(target = "outcome", expression = "java(toOutcomeEntity(req.getOutcome()))")
  @Mapping(target = "service", expression = "java(toServiceNameEntity(req.getService()))")
  public abstract AuditLog toEntity(CreateAuditLogRequest req);

  // ── entity.AuditLog → generated model.AuditLog ───────────────────────────

  @Mapping(
      target = "tenantId",
      expression = "java(org.openapitools.jackson.nullable.JsonNullable.of(entity.getTenantId()))")
  @Mapping(
      target = "errorMessage",
      expression =
          "java(org.openapitools.jackson.nullable.JsonNullable.of(entity.getErrorMessage()))")
  @Mapping(
      target = "createdAt",
      expression = "java(entity.getCreatedAt().atOffset(java.time.ZoneOffset.UTC))")
  @Mapping(
      target = "target",
      expression =
          "java(org.openapitools.jackson.nullable.JsonNullable.of(toTargetModel(entity.getTarget())))")
  @Mapping(target = "actor", expression = "java(toActorModel(entity.getActor()))")
  @Mapping(target = "outcome", expression = "java(toOutcomeModel(entity.getOutcome()))")
  @Mapping(target = "service", expression = "java(toServiceModel(entity.getService()))")
  public abstract com.graspear.conSync.auditLog.service.model.AuditLog toModel(AuditLog entity);

  // ── Actor: generated model ↔ entity ──────────────────────────────────────

  @Mapping(target = "role", expression = "java(toActorRoleEntity(actor.getRole()))")
  public abstract com.graspear.conSync.auditLog.repository.entity.Actor toActorEntity(
      com.graspear.conSync.auditLog.service.model.Actor actor);

  @Mapping(target = "role", expression = "java(toActorRoleModel(actor.getRole()))")
  public abstract com.graspear.conSync.auditLog.service.model.Actor toActorModel(
      com.graspear.conSync.auditLog.repository.entity.Actor actor);

  // ── Target: generated model ↔ entity ─────────────────────────────────────

  public abstract com.graspear.conSync.auditLog.repository.entity.Target toTargetEntity(
      com.graspear.conSync.auditLog.service.model.Target target);

  public abstract com.graspear.conSync.auditLog.service.model.Target toTargetModel(
      com.graspear.conSync.auditLog.repository.entity.Target target);

  // ── Enum converters ───────────────────────────────────────────────────────

  public com.graspear.conSync.auditLog.repository.entity.ActorRole toActorRoleEntity(
      com.graspear.conSync.auditLog.service.model.ActorRole role) {
    if (role == null) return null;
    return com.graspear.conSync.auditLog.repository.entity.ActorRole.fromValue(role.getValue());
  }

  public com.graspear.conSync.auditLog.service.model.ActorRole toActorRoleModel(
      com.graspear.conSync.auditLog.repository.entity.ActorRole role) {
    if (role == null) return null;
    return com.graspear.conSync.auditLog.service.model.ActorRole.fromValue(role.getValue());
  }

  public com.graspear.conSync.auditLog.repository.entity.Outcome toOutcomeEntity(
      com.graspear.conSync.auditLog.service.model.Outcome outcome) {
    if (outcome == null) return null;
    return com.graspear.conSync.auditLog.repository.entity.Outcome.fromValue(outcome.getValue());
  }

  public com.graspear.conSync.auditLog.service.model.Outcome toOutcomeModel(
      com.graspear.conSync.auditLog.repository.entity.Outcome outcome) {
    if (outcome == null) return null;
    return com.graspear.conSync.auditLog.service.model.Outcome.fromValue(outcome.getValue());
  }

  public com.graspear.conSync.auditLog.repository.entity.ServiceName toServiceNameEntity(
      com.graspear.conSync.auditLog.service.model.Service service) {
    if (service == null) return null;
    return com.graspear.conSync.auditLog.repository.entity.ServiceName.fromValue(service.getValue());
  }

  public com.graspear.conSync.auditLog.service.model.Service toServiceModel(
      com.graspear.conSync.auditLog.repository.entity.ServiceName service) {
    if (service == null) return null;
    return com.graspear.conSync.auditLog.service.model.Service.fromValue(service.getValue());
  }

  // ── JsonNullable helpers (used in expressions above) ─────────────────────

  protected <T> T unwrap(JsonNullable<T> nullable) {
    return nullable != null && nullable.isPresent() ? nullable.get() : null;
  }

  protected <T> JsonNullable<T> wrap(T value) {
    return JsonNullable.of(value);
  }
}
