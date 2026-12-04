package com.restaurant.system.service;

import com.restaurant.system.dto.request.auth.ForgotPasswordRequest;
import com.restaurant.system.dto.request.auth.ResetPasswordRequest;
import com.restaurant.system.dto.response.auth.MessageResponse;


public interface ResetPasswordService {
    MessageResponse resetPassword(ResetPasswordRequest reset);
    MessageResponse forgotPassword(ForgotPasswordRequest forgot);
}
