package com.restaurant.system.dto.response;

import java.time.LocalDateTime;

public record AuditLogResponse(Long id, String actor, String action, String entityType,
                               String entityId, String details, LocalDateTime createdAt) {
}
