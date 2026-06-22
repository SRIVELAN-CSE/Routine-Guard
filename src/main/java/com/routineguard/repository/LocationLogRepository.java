package com.routineguard.repository;

import com.routineguard.entity.LocationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocationLogRepository extends JpaRepository<LocationLog, Long> {
    List<LocationLog> findByUserIdOrderByLogTimeDesc(Long userId);
    List<LocationLog> findTop5ByOrderByLogTimeDesc();
    Optional<LocationLog> findTopByUserIdOrderByLogTimeDesc(Long userId);
    long countByUserId(Long userId);
}
