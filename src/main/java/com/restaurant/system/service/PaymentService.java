package com.restaurant.system.service;

import com.restaurant.system.dto.request.PaymentRequest;
import com.restaurant.system.entity.DiningSessionEntity;
import com.restaurant.system.entity.PaymentEntity;
import com.restaurant.system.enums.SessionStatus;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.repository.DiningSessionRepository;
import com.restaurant.system.repository.PaymentRepository;
import com.restaurant.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final DiningSessionRepository sessionRepository;
    private final DiningSessionService diningSessionService;
    private final AuditLogService auditLogService;

    @Transactional
    public PaymentEntity receive(PaymentRequest request, String receivedByUsername) {
        DiningSessionEntity session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Dining session not found: " + request.getSessionId()));
        if (session.getStatus() != SessionStatus.BUILD || session.getTotalAmount() == null)
            throw new IllegalStateException("Session must be billed before payment");
        if (request.getAmountTendered().compareTo(request.getAmount()) < 0)
            throw new IllegalArgumentException("Amount tendered cannot be less than amount paid");

        BigDecimal alreadyPaid = paymentRepository.findBySessionIdOrderByPaidAtDesc(session.getId()).stream()
                .map(PaymentEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = session.getTotalAmount().subtract(alreadyPaid);
        if (remaining.signum() <= 0) throw new IllegalStateException("Session is already fully paid");
        if (request.getAmount().compareTo(remaining) > 0)
            throw new IllegalArgumentException("Payment amount cannot exceed remaining balance " + remaining);

        Long receiverId = userRepository.findByUsername(receivedByUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated cashier not found: " + receivedByUsername))
                .getId();

        PaymentEntity payment = new PaymentEntity();
        payment.setSessionId(session.getId());
        payment.setReceivedBy(receiverId);
        payment.setMethod(request.getMethod());
        payment.setAmount(request.getAmount());
        payment.setAmountTendered(request.getAmountTendered());
        payment.setPaymentReference(request.getPaymentReference());
        payment.setPaidAt(LocalDateTime.now());
        payment = paymentRepository.save(payment);
        auditLogService.record("PAYMENT_RECEIVED", "PAYMENT", payment.getId(),
                "Received " + payment.getAmount() + " for session " + session.getId());
        if (alreadyPaid.add(payment.getAmount()).compareTo(session.getTotalAmount()) >= 0)
            diningSessionService.closeAndReleaseTable(session, receiverId);
        return payment;
    }

    @Transactional(readOnly = true)
    public List<PaymentEntity> getBySession(Long sessionId) {
        if (!sessionRepository.existsById(sessionId))
            throw new ResourceNotFoundException("Dining session not found: " + sessionId);
        return paymentRepository.findBySessionIdOrderByPaidAtDesc(sessionId);
    }
}
