package com.restaurant.system.service;

import com.restaurant.system.dto.request.auth.GoogleLoginRequest;
import com.restaurant.system.dto.request.auth.GoogleRegisterRequest;
import com.restaurant.system.dto.response.auth.LoginResponse;

public interface GoogleAuthService {
    LoginResponse loginWithGoogle(GoogleLoginRequest request);

    LoginResponse registerWithGoogle(GoogleRegisterRequest request);
}