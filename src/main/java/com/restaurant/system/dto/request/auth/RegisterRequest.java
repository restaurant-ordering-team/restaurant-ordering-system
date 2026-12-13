package com.restaurant.system.dto.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class RegisterRequest {

    @NotNull(message= "Username must be not blank")
    @Size(min = 2, max = 50, message= "Email must be required 6 or 8 characters!")
    private String username;

    @NotBlank(message= "Email must be not blank!")
    private String email;

    @NotBlank(message = "Password must not be blank")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}
