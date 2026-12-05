package com.restaurant.system.service;

import com.restaurant.system.dto.request.DiningSessionRequest;
import com.restaurant.system.dto.request.SessionBillRequest;
import com.restaurant.system.entity.DiningSessionEntity;
import com.restaurant.system.entity.OrderEntity;
import com.restaurant.system.entity.OrderItemEntity;
import com.restaurant.system.entity.RestaurantTablesEntity;
import com.restaurant.system.enums.ItemStatus;
import com.restaurant.system.enums.OrderStatus;
import com.restaurant.system.enums.SessionStatus;
import com.restaurant.system.enums.TablesStatus;
import com.restaurant.system.exception.ResourceNotFoundException;
import com.restaurant.system.repository.DiningSessionRepository;
import com.restaurant.system.repository.OrderRepository;
import com.restaurant.system.repository.PaymentRepository;
import com.restaurant.system.repository.RestaurantTablesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DiningSessionService {
    private final DiningSessionRepository sessionRepository;
    private final RestaurantTablesRepository tablesRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public DiningSessionEntity open(DiningSessionRequest request) {
        RestaurantTablesEntity table = tablesRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found: " + request.getTableId()));
        if (sessionRepository.existsByTableIdAndStatusIn(request.getTableId(), List.of(SessionStatus.OPEN, SessionStatus.BUILD)))
            throw new IllegalStateException("Table already has an active dining session");
        if (table.getStatus() == TablesStatus.OCCUPIED)
            throw new IllegalStateException("Table is already occupied");

        DiningSessionEntity session = new DiningSessionEntity();
        session.setTableId(request.getTableId());
        session.setOpenedBy(request.getOpenedBy());
        session.setGuestCount(request.getGuestCount());
        session.setStatus(SessionStatus.OPEN);
        session.setOpenedAt(LocalDateTime.now());
        table.setStatus(TablesStatus.OCCUPIED);
        tablesRepository.save(table);
        session = sessionRepository.save(session);
        auditLogService.record("DINING_SESSION_OPENED", "DINING_SESSION", session.getId(), "Opened for table " + table.getTableNumber());
        return session;
    }

    @Transactional(readOnly = true)
    public DiningSessionEntity get(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining session not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<DiningSessionEntity> list(SessionStatus status, Long tableId) {
        if (tableId != null) return sessionRepository.findByTableIdOrderByOpenedAtDesc(tableId);
        if (status != null) return sessionRepository.findByStatus(status);
        return sessionRepository.findAll();
    }

    @Transactional
    public DiningSessionEntity bill(Long id, SessionBillRequest request) {
        DiningSessionEntity session = get(id);
        if (session.getStatus() != SessionStatus.OPEN)
            throw new IllegalStateException("Only an open session can be billed");
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderEntity order : orderRepository.findBySessionId(id)) {
            if (order.getStatus() == OrderStatus.CANCELED) continue;
            for (OrderItemEntity item : order.getItems()) {
                if (item.getStatus() != ItemStatus.CANCELED) {
                    subtotal = subtotal.add(item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())));
                }
            }
        }
        BigDecimal discount = request.getDiscountAmount() == null ? BigDecimal.ZERO : request.getDiscountAmount();
        BigDecimal taxRate = request.getTaxRate() == null ? BigDecimal.ZERO : request.getTaxRate();
        if (discount.compareTo(subtotal) > 0) throw new IllegalArgumentException("Discount cannot exceed subtotal");
        BigDecimal tax = subtotal.subtract(discount).multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        session.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        session.setDiscountAmount(discount.setScale(2, RoundingMode.HALF_UP));
        session.setTaxRate(taxRate);
        session.setTaxAmount(tax);
        session.setTotalAmount(subtotal.subtract(discount).add(tax).setScale(2, RoundingMode.HALF_UP));
        session.setBilledAt(LocalDateTime.now());
        session.setStatus(SessionStatus.BUILD);
        session = sessionRepository.save(session);
        auditLogService.record("DINING_SESSION_BILLED", "DINING_SESSION", id, "Bill total " + session.getTotalAmount());
        return session;
    }

    @Transactional
    public DiningSessionEntity close(Long id, Long closedBy) {
        DiningSessionEntity session = get(id);
        if (session.getStatus() != SessionStatus.BUILD)
            throw new IllegalStateException("Only a billed session can be closed");
        BigDecimal paid = paymentRepository.findBySessionIdOrderByPaidAtDesc(id).stream()
                .map(payment -> payment.getAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paid.compareTo(session.getTotalAmount()) < 0)
            throw new IllegalStateException("Session has an outstanding balance");
        return closeAndReleaseTable(session, closedBy);
    }

    @Transactional
    public DiningSessionEntity closeAndReleaseTable(DiningSessionEntity session, Long closedBy) {
        session.setStatus(SessionStatus.CLOSED);
        session.setClosedBy(closedBy);
        session.setClosedAt(LocalDateTime.now());
        DiningSessionEntity saved = sessionRepository.save(session);
        tablesRepository.findById(session.getTableId()).ifPresent(table -> {
            table.setStatus(TablesStatus.AVALIABLE);
            tablesRepository.save(table);
        });
        auditLogService.record("DINING_SESSION_CLOSED", "DINING_SESSION", session.getId(), "Session closed");
        return saved;
    }
}
