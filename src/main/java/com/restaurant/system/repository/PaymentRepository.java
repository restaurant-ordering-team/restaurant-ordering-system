package com.restaurant.system.repository;

import com.restaurant.system.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    List<PaymentEntity> findBySessionIdOrderByPaidAtDesc(Long sessionId);
}
