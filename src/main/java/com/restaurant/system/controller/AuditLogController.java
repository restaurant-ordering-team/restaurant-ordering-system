package com.restaurant.system.controller;

import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.AuditLogResponse;
import com.restaurant.system.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> search(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must be before or equal to to");
        }
        Page<AuditLogResponse> result = auditLogService.search(actor, action, entityType, from, to,
                        PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                                Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(log -> new AuditLogResponse(log.getId(), log.getActor(), log.getAction(),
                        log.getEntityType(), log.getEntityId(), log.getDetails(), log.getCreatedAt()));
        return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved", result));
    }
}
