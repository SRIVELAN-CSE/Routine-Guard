package com.routineguard.repository;

import com.routineguard.entity.SafetyCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SafetyCheckRepository extends JpaRepository<SafetyCheck, Long> {
    List<SafetyCheck> findByUserIdOrderByRequestedTimeDesc(Long userId);
    List<SafetyCheck> findByResponseStatusOrderByRequestedTimeDesc(String responseStatus);
    Optional<SafetyCheck> findTopByUserIdOrderByRequestedTimeDesc(Long userId);
    long countByResponseStatus(String responseStatus);
}
