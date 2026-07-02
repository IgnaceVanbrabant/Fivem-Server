package city.horizonrp.api.service;

import city.horizonrp.api.domain.AuditLogEntry;
import city.horizonrp.api.repository.AuditLogRepository;
import city.horizonrp.api.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists an audit trail of privileged (staff/admin) actions: who viewed or
 * replied to which ticket, who changed which store item, etc.
 */
@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void record(AuthenticatedUser actor, String action, String targetType, Long targetId, String detail) {
        AuditLogEntry entry = new AuditLogEntry();
        entry.setActorId(actor.id());
        entry.setActorName(actor.username());
        entry.setAction(action);
        entry.setTargetType(targetType);
        entry.setTargetId(targetId);
        entry.setDetail(detail);
        repository.save(entry);
    }
}
