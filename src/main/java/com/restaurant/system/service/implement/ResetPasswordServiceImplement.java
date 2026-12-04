package com.restaurant.system.service.implement;

import com.restaurant.system.dto.request.auth.ForgotPasswordRequest;
import com.restaurant.system.dto.request.auth.ResetPasswordRequest;
import com.restaurant.system.dto.response.auth.MessageResponse;
import com.restaurant.system.entity.ResetPasswordEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.exception.BadRequestException;
import com.restaurant.system.repository.ResetPasswordRepository;
import com.restaurant.system.repository.UserRepository;
import com.restaurant.system.service.EmailService;
import com.restaurant.system.service.ResetPasswordService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ResetPasswordServiceImplement implements ResetPasswordService {

    private static final String GENERIC_MESSAGE =
            "If an account with that email exists, a verification code has been sent.";
    private static final String INVALID_OTP_MESSAGE = "Invalid or expired verification code";

    private final SecureRandom secureRandom = new SecureRandom();
    private final UserRepository userRepository;
    private final ResetPasswordRepository resetPasswordRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final long expiryMinutes;
    private final int maxAttempts;
    private final long resendCooldownSeconds;

    public ResetPasswordServiceImplement(
            UserRepository userRepository,
            ResetPasswordRepository resetPasswordRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.otp.expiry-minutes}") long expiryMinutes,
            @Value("${app.otp.max-attempts}") int maxAttempts,
            @Value("${app.otp.resend-cooldown-seconds}") long resendCooldownSeconds
    ) {
        this.userRepository = userRepository;
        this.resetPasswordRepository = resetPasswordRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.expiryMinutes = expiryMinutes;
        this.maxAttempts = maxAttempts;
        this.resendCooldownSeconds = resendCooldownSeconds;
    }

    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public MessageResponse resetPassword(ResetPasswordRequest reset) {
        String email = reset.getEmail().trim().toLowerCase();

        ResetPasswordEntity otp = resetPasswordRepository
                .findTopByEmailOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new BadRequestException(INVALID_OTP_MESSAGE));

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            resetPasswordRepository.delete(otp);
            throw new BadRequestException(INVALID_OTP_MESSAGE);
        }

        if (otp.getAttempts() >= maxAttempts) {
            resetPasswordRepository.delete(otp);
            throw new BadRequestException("Too many attempts. Please request a new code.");
        }

        if (!passwordEncoder.matches(reset.getOtp(), otp.getOtpHash())) {
            otp.setAttempts(otp.getAttempts() + 1);
            resetPasswordRepository.save(otp);
            throw new BadRequestException(INVALID_OTP_MESSAGE);
        }

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(INVALID_OTP_MESSAGE));

        user.setPassword(passwordEncoder.encode(reset.getNewPassword()));
        userRepository.save(user);
        resetPasswordRepository.deleteAllByEmail(email);

        return new MessageResponse("Password reset successful.");
    }

    @Override
    public MessageResponse forgotPassword(ForgotPasswordRequest forgot) {
        String email = forgot.getEmail().trim().toLowerCase();

        // Same reply whether or not the account exists
        if (userRepository.findByEmail(email).isEmpty()) {
            return new MessageResponse(GENERIC_MESSAGE);
        }

        Optional<ResetPasswordEntity> last =
                resetPasswordRepository.findTopByEmailOrderByCreatedAtDesc(email);

        if (last.isPresent() && last.get().getCreatedAt()
                .isAfter(LocalDateTime.now().minusSeconds(resendCooldownSeconds))) {
            return new MessageResponse(GENERIC_MESSAGE);
        }

        resetPasswordRepository.deleteAllByEmail(email);

        String otp = generateOtp();
        ResetPasswordEntity otpEntity = new ResetPasswordEntity(
                email,
                passwordEncoder.encode(otp),
                LocalDateTime.now().plusMinutes(expiryMinutes));
        resetPasswordRepository.save(otpEntity);

        emailService.otpEmail(otp, email, expiryMinutes);   // otp first, then email

        return new MessageResponse(GENERIC_MESSAGE);
    }

    @Scheduled(fixedRate = 3_600_000)
    @Transactional
    public void cleanupExpiredOtps() {
        resetPasswordRepository.deleteExpired(LocalDateTime.now());
    }

    private String generateOtp() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}