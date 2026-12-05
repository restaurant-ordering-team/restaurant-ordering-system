package com.restaurant.system.controller.auth;

import com.restaurant.system.dto.request.auth.GoogleLoginRequest;
import com.restaurant.system.dto.request.auth.GoogleRegisterRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.auth.LoginResponse;
import com.restaurant.system.service.GoogleAuthService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/google")
@RequiredArgsConstructor
public class GoogleAuthController {
    private final GoogleAuthService googleAuthService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody GoogleLoginRequest googleLoginRequest) {
        return new ResponseEntity<>(ApiResponse.success("Login with Google successful!",
                googleAuthService.loginWithGoogle(googleLoginRequest)), HttpStatus.CREATED);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<LoginResponse>>
    register(@RequestBody GoogleRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Register with google success",googleAuthService.registerWithGoogle(request)
        ));
    }
}
