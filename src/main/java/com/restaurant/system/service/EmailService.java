package com.restaurant.system.service;

public interface EmailService{
    void otpEmail(String otp, String to, Long expiryMinutes);
}
