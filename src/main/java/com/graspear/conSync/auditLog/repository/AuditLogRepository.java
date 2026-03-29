package com.graspear.conSync.auditLog.repository;

import com.graspear.conSync.auditLog.repository.entity.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/** Spring Data MongoDB repository for audit log documents. */
@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {}
