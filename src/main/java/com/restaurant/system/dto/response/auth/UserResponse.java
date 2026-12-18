package com.restaurant.system.dto.response.auth;

import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.enums.roles.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String profilePictureUrl;
    private RoleUser role;
    private UserStatus status;

    private LocalDateTime lockTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
