package com.restaurant.system.controller;

import com.restaurant.system.dto.request.ContactMessageRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.entity.ContactMessageEntity;
import com.restaurant.system.enums.ContactMessageStatus;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.repository.ContactMessageRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactMessageController {
    private final ContactMessageRepository repository;

    @PostMapping
    public ResponseEntity<ApiResponse<ContactMessageEntity>> submit(
            @Valid @RequestBody ContactMessageRequest request) {
        ContactMessageEntity message = repository.save(new ContactMessageEntity(
                request.getName(), request.getEmail(), request.getSubject(), request.getMessage()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Your message was sent.", message));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ContactMessageEntity>>> list() {
        return ResponseEntity.ok(ApiResponse.success(
                "Contact messages retrieved", repository.findAllByOrderByCreatedAtDesc()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContactMessageEntity>> updateStatus(
            @PathVariable Long id,
            @RequestParam ContactMessageStatus status) {
        ContactMessageEntity message = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact message not found: " + id));
        message.setStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Contact message status updated", repository.save(message)));
    }
}
