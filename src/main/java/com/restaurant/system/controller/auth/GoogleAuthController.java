package com.restaurant.system.controller.auth;

import com.restaurant.system.dto.request.auth.GoogleLoginRequest;
import com.restaurant.system.dto.request.auth.GoogleRegisterRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.auth.LoginResponse;
import com.restaurant.system.service.GoogleAuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/google")
@RequiredArgsConstructor
@Tag(name = "GoogleAuth", description = "Google OAuth login and registration")
public class GoogleAuthController {
    private final GoogleAuthService googleAuthService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody GoogleLoginRequest googleLoginRequest) {
        return ResponseEntity.ok(ApiResponse.success("Login with Google successful!",
                googleAuthService.loginWithGoogle(googleLoginRequest)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody GoogleRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Register with google success", googleAuthService.registerWithGoogle(request)));
    }
}
