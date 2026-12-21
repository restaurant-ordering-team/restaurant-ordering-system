package com.restaurant.system.repository;


import com.restaurant.system.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findBySessionId(Long sessionId);
    List<OrderEntity> findBySubmittedByUsernameOrderByCreatedAtDesc(String username);
}
