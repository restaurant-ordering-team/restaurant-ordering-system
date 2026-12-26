package com.restaurant.system.repository;

import com.restaurant.system.entity.DiningSessionEntity;
import com.restaurant.system.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DiningSessionRepository extends JpaRepository<DiningSessionEntity, Long> {

    Optional<DiningSessionEntity> findByTableIdAndStatus(Long tableId, SessionStatus status);

    List<DiningSessionEntity> findByTableIdInAndStatus(Collection<Long> tableIds, SessionStatus status);

    boolean existsByTableIdAndStatusIn(Long tableId, Collection<SessionStatus> statuses);

    List<DiningSessionEntity> findByStatus(SessionStatus status);

    List<DiningSessionEntity> findByTableIdOrderByOpenedAtDesc(Long tableId);

    List<DiningSessionEntity> findByOpenedBy(Long userId);
}
