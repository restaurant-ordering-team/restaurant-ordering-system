package com.restaurant.system.Controller.auth;

import com.restaurant.system.dto.request.auth.ForgotPasswordRequest;
import com.restaurant.system.dto.request.auth.ResetPasswordRequest;
import com.restaurant.system.dto.response.ApiResponse;
import com.restaurant.system.dto.response.auth.MessageResponse;
import com.restaurant.system.service.ResetPasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class ResetPasswordController {
    private final ResetPasswordService resetPasswordService;

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<MessageResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest  forgotPasswordRequest
            ){
        return new ResponseEntity<>(ApiResponse.success("Otp is sent",
                resetPasswordService.forgotPassword(forgotPasswordRequest)), HttpStatus.OK);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<MessageResponse>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest resetPasswordRequest
    ){
        return new ResponseEntity<>(ApiResponse.success("Reset-password successful!",
                resetPasswordService.resetPassword(resetPasswordRequest)), HttpStatus.OK);
    }
}
