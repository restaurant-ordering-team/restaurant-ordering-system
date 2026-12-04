package com.restaurant.system.dto.request.auth;

import com.restaurant.system.enums.roles.RoleUser;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class GoogleRegisterRequest {
    @NotBlank(message = "Google ID token is required")
    private String idToken;

    private RoleUser role;

}
