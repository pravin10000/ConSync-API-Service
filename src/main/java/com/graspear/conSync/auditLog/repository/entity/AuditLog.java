package com.graspear.conSync.auditLog.repository.entity;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Immutable audit log document. Append-only — never updated or soft-deleted.
 *
 * <p>MongoDB indexes required:
 *
 * <pre>
 *   db.audit_logs.createIndex({ createdAt: 1 }, { expireAfterSeconds: 31536000 })  // 365-day TTL
 *   db.audit_logs.createIndex({ createdAt: -1 })
 *   db.audit_logs.createIndex({ "actor.role": 1 })
 *   db.audit_logs.createIndex({ "target.action": 1 })
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_logs")
public class AuditLog {

  @Id private String _id;

  /** Caller-generated primary key: aud- prefix + UUID v4. */
  @Indexed(unique = true)
  private String uuid;

  /** Tenant UUID reference. Null for platform-level super_admin actions. */
  private String tenantId;

  /** Denormalised actor snapshot. */
  private Actor actor;

  /** Target resource metadata. Null for LOGIN/LOGOUT/platform actions. */
  private Target target;

  private Outcome outcome;

  /** Error detail when outcome is FAILURE. Null on SUCCESS. */
  private String errorMessage;

  /** ISO 8601 timestamp of the action — base for 365-day TTL index. */
  @Indexed private Instant createdAt;

  private ServiceName service;

  /** Originating microservice port (3001–3013). */
  private int servicePort;
}
