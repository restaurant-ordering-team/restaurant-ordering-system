package com.restaurant.system.mapper;

import com.restaurant.system.dto.request.auth.UserRequest;
import com.restaurant.system.dto.response.auth.UserResponse;
import com.restaurant.system.entity.RolesEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.enums.roles.UserStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {
    public static UserEntity toEntity(UserRequest request) {
        if (request == null) return null;

        String username = request.getUsername() != null ? request.getUsername().trim() : null;
        String displayName = (request.getDisplayName() != null && !request.getDisplayName().isBlank())
                ? request.getDisplayName().trim()
                : username;

        UserEntity user = new UserEntity();
        user.setUsername(username);
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            user.setEmail(request.getEmail().trim().toLowerCase());
        }
        user.setDisplayName(displayName);
        user.setPassword(request.getPassword());   // raw here; encode it in the service
        return user;
    }

    public static UserResponse toResponse(UserEntity user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .profilePictureUrl(user.getProfilePictureUrl())
                .role(resolvePrimaryRole(user))
                .status(resolveStatus(user))
                .lockTime(user.getLockTime())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static List<UserResponse> toUserReponseList(List<UserEntity> users) {
        return users.stream().map(UserMapper::toResponse).toList();
    }

    public static void updateUser(UserEntity user, UserRequest userRequest) {
        if (user == null || userRequest == null) return;
        String username = userRequest.getUsername() != null ? userRequest.getUsername().trim() : null;
        user.setUsername(username);
        if (userRequest.getDisplayName() != null && !userRequest.getDisplayName().isBlank()) {
            user.setDisplayName(userRequest.getDisplayName().trim());
        }
    }

    private static RoleUser resolvePrimaryRole(UserEntity user) {
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return RoleUser.PUBLIC_USER;
        }
        Set<RoleUser> names = user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(RolesEntity::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (names.contains(RoleUser.ADMIN)) return RoleUser.ADMIN;
        if (names.contains(RoleUser.KITCHEN_STAFF)) return RoleUser.KITCHEN_STAFF;
        if (names.contains(RoleUser.CASHIER)) return RoleUser.CASHIER;
        if (names.contains(RoleUser.WAITER)) return RoleUser.WAITER;
        return RoleUser.PUBLIC_USER;
    }

    private static UserStatus resolveStatus(UserEntity user) {
        if (user.getLockTime() != null) {
            return UserStatus.LOCKED;
        }
        if (!user.isEnabled()) {
            return UserStatus.INACTIVE;
        }
        return UserStatus.ACTIVE;
    }
}
