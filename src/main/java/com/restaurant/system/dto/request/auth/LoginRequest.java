package com.restaurant.system.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginRequest {
    @NotNull
    @Size(min = 2, max = 20, message = "Username must be required, and completely")
    private String username;

    @NotNull
    @NotBlank
    @Size(min = 8, message = "Password must be required!")
    private String password;
}
