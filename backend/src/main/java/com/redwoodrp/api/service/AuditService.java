package com.redwoodrp.api.service;

import com.redwoodrp.api.domain.AppUser;
import com.redwoodrp.api.domain.AuditLog;
import com.redwoodrp.api.repository.AuditLogRepository;
import com.redwoodrp.api.repository.UserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditService(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void record(UUID actorId, String action, String targetType, UUID targetId, String metadata) {
        AppUser actor = userRepository.findById(actorId).orElse(null);
        auditLogRepository.save(new AuditLog(actor, action, targetType, targetId, metadata));
    }
}
