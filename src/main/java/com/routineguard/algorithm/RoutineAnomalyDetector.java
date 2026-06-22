package com.routineguard.algorithm;

import com.routineguard.entity.LocationLog;
import com.routineguard.entity.Routine;
import com.routineguard.entity.SafetyCheck;
import com.routineguard.entity.User;
import com.routineguard.repository.RoutineRepository;
import com.routineguard.repository.SafetyCheckRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class RoutineAnomalyDetector {

    private final RoutineRepository routineRepository;
    private final SafetyCheckRepository safetyCheckRepository;

    public RoutineAnomalyDetector(RoutineRepository routineRepository,
                                  SafetyCheckRepository safetyCheckRepository) {
        this.routineRepository = routineRepository;
        this.safetyCheckRepository = safetyCheckRepository;
    }

    public int calculateRiskScore(User user, LocationLog locationLog) {
        int riskScore = 0;

        if (checkExpectedLocation(user, locationLog)) {
            riskScore += 25;
        }
        if (checkDelayTime(user, locationLog)) {
            riskScore += 20;
        }
        if (checkUnknownLocation(user, locationLog)) {
            riskScore += 30;
        }
        if (checkNoMovement(locationLog)) {
            riskScore += 20;
        }
        if (checkSafetyCheckMissed(user, locationLog)) {
            riskScore += 25;
        }

        return Math.min(riskScore, 100);
    }

    public String detectDeviationReason(User user, LocationLog locationLog) {
        List<String> reasons = new ArrayList<>();

        if (checkExpectedLocation(user, locationLog)) {
            reasons.add("User is not at the expected routine location");
        }
        if (checkDelayTime(user, locationLog)) {
            reasons.add("User is late beyond the allowed delay");
        }
        if (checkUnknownLocation(user, locationLog)) {
            reasons.add("User is at an unknown location");
        }
        if (checkNoMovement(locationLog)) {
            reasons.add("No movement detected for a long time");
        }
        if (checkSafetyCheckMissed(user, locationLog)) {
            reasons.add("Safety check-in appears to be missed");
        }

        if (reasons.isEmpty()) {
            return "No major deviation detected";
        }
        return String.join("; ", reasons);
    }

    public boolean checkExpectedLocation(User user, LocationLog locationLog) {
        return getCurrentRoutine(user)
                .map(routine -> !routine.getExpectedPlace().equalsIgnoreCase(locationLog.getLocationName()))
                .orElse(false);
    }

    public boolean checkDelayTime(User user, LocationLog locationLog) {
        return getCurrentRoutine(user)
                .map(routine -> {
                    LocalDateTime expectedDateTime = locationLog.getLogTime().toLocalDate().atTime(routine.getExpectedArrivalTime());
                    long allowedDelay = routine.getAllowedDelayMinutes() == null ? 15 : routine.getAllowedDelayMinutes();
                    long delayedMinutes = Duration.between(expectedDateTime, locationLog.getLogTime()).toMinutes();
                    return delayedMinutes > allowedDelay;
                })
                .orElse(false);
    }

    public boolean checkUnknownLocation(User user, LocationLog locationLog) {
        return routineRepository.findByUserId(user.getId())
                .stream()
                .filter(Routine::isActive)
                .noneMatch(routine -> routine.getExpectedPlace().equalsIgnoreCase(locationLog.getLocationName()));
    }

    public boolean checkNoMovement(LocationLog locationLog) {
        return locationLog.getMovementStatus() != null && locationLog.getMovementStatus().equalsIgnoreCase("NO_MOVEMENT");
    }

    private boolean checkSafetyCheckMissed(User user, LocationLog locationLog) {
        Optional<SafetyCheck> latestSafetyCheck = safetyCheckRepository.findTopByUserIdOrderByRequestedTimeDesc(user.getId());
        if (latestSafetyCheck.isEmpty()) {
            return true;
        }

        SafetyCheck safetyCheck = latestSafetyCheck.get();
        if ("PENDING".equalsIgnoreCase(safetyCheck.getResponseStatus())) {
            return Duration.between(safetyCheck.getRequestedTime(), locationLog.getLogTime()).toHours() >= 12;
        }

        return Duration.between(safetyCheck.getRequestedTime(), locationLog.getLogTime()).toHours() >= 24;
    }

    private Optional<Routine> getCurrentRoutine(User user) {
        List<Routine> routines = routineRepository.findByUserIdAndActiveTrueOrderByExpectedArrivalTimeAsc(user.getId());
        if (routines.isEmpty()) {
            return Optional.empty();
        }
        return routines.stream().min(Comparator.comparing(Routine::getExpectedArrivalTime));
    }
}
