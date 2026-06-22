package com.routineguard.repository;

import com.routineguard.entity.Routine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoutineRepository extends JpaRepository<Routine, Long> {
    List<Routine> findByUserId(Long userId);
    List<Routine> findByUserIdOrderByExpectedArrivalTimeAsc(Long userId);
    List<Routine> findByUserIdAndActiveTrueOrderByExpectedArrivalTimeAsc(Long userId);
    long countByUserId(Long userId);
}
