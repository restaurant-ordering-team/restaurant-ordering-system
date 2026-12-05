package com.restaurant.system.service;

import com.restaurant.system.entity.AuditLogEntity;
import com.restaurant.system.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository repository;

    public void record(String action, String entityType, Object entityId, String details) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AuditLogEntity log = new AuditLogEntity();
        log.setActor(authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName()) ? authentication.getName() : null);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId == null ? null : String.valueOf(entityId));
        log.setDetails(details);
        repository.save(log);
    }

    public Page<AuditLogEntity> search(String actor, String action, String entityType,
                                      LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Specification<AuditLogEntity> spec = (root, query, cb) -> cb.conjunction();
        if (actor != null && !actor.isBlank())
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("actor")), actor.trim().toLowerCase()));
        if (action != null && !action.isBlank())
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("action")), action.trim().toLowerCase()));
        if (entityType != null && !entityType.isBlank())
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("entityType")), entityType.trim().toLowerCase()));
        if (from != null)
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        if (to != null)
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to));
        return repository.findAll(spec, pageable);
    }
}
