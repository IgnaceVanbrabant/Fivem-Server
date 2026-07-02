package com.fivemserver.rpdemo.repository;

import com.fivemserver.rpdemo.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
