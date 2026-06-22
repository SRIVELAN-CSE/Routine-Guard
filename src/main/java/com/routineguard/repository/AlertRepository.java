package com.routineguard.repository;

import com.routineguard.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByUserIdOrderByAlertTimeDesc(Long userId);
    List<Alert> findTop10ByOrderByAlertTimeDesc();
    long countByAlertStatusIn(List<String> alertStatuses);
}
