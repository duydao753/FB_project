package com.bql.feedback.repository;

import com.bql.feedback.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop100ByOrderByCreatedAtDescIdDesc();
    List<AuditLog> findTop100ByActionOrderByCreatedAtDescIdDesc(String action);
}
