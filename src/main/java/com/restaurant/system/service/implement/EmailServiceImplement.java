package com.restaurant.system.service.implement;

import com.restaurant.system.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImplement implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImplement.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Async
    @Override
    public void otpEmail(String otp, String to, Long expiryMinutes) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(from);
            mailMessage.setTo(to);
            mailMessage.setSubject("Reset Password");
            mailMessage.setText(
                    "Your password reset code is: " + otp + "\n\n"
                            + "This code expires in " + expiryMinutes + " minutes.\n"
                            + "If you did not request this, you can ignore this email."
            );

            mailSender.send(mailMessage);

        } catch (Exception e) {
            log.error("Failed to send OTP email", e);
        }
    }
}