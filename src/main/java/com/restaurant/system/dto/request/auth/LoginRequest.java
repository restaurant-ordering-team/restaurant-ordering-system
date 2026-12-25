package com.restaurant.system.dto.request.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginRequest {

    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
    private String username;

    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private boolean rememberMe;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @AssertTrue(message = "Username or email is required")
    public boolean isIdentifierPresent() {
        return (username != null && !username.isBlank()) || (email != null && !email.isBlank());
    }
}
