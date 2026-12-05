package com.restaurant.system.controller;

import com.restaurant.system.dto.request.AppSettingRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.entity.AppSettingEntity;
import com.restaurant.system.repository.AppSettingRepository;
import com.restaurant.system.service.AuditLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AppSettingController {
    private final AppSettingRepository repository;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AppSettingEntity>>> list() {
        return ResponseEntity.ok(ApiResponse.success("Settings retrieved", repository.findAll()));
    }

    @GetMapping("/{key}")
    public ResponseEntity<ApiResponse<AppSettingEntity>> get(@PathVariable String key) {
        AppSettingEntity setting = repository.findById(key).orElse(null);
        if (setting == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(ApiResponse.success("Setting retrieved", setting));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<AppSettingEntity>> save(@Valid @RequestBody AppSettingRequest request) {
        String key = request.getKey().trim();
        AppSettingEntity setting = repository.findById(key).orElseGet(AppSettingEntity::new);
        boolean created = setting.getKey() == null;
        setting.setKey(key);
        setting.setValue(request.getValue());
        setting.setDescription(request.getDescription());
        setting = repository.save(setting);
        auditLogService.record(created ? "SETTING_CREATED" : "SETTING_UPDATED", "APP_SETTING", key,
                created ? "Setting created" : "Setting updated");
        return ResponseEntity.ok(ApiResponse.success("Setting saved", setting));
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String key) {
        AppSettingEntity setting = repository.findById(key).orElse(null);
        if (setting == null) return ResponseEntity.notFound().build();
        repository.delete(setting);
        auditLogService.record("SETTING_DELETED", "APP_SETTING", key, "Setting deleted");
        return ResponseEntity.ok(ApiResponse.success("Setting deleted", null));
    }
}
