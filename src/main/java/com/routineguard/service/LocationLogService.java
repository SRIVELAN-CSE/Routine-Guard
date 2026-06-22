package com.routineguard.service;

import com.routineguard.algorithm.RoutineAnomalyDetector;
import com.routineguard.entity.Alert;
import com.routineguard.entity.LocationLog;
import com.routineguard.entity.SafetyCheck;
import com.routineguard.entity.User;
import com.routineguard.repository.LocationLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LocationLogService {

    private final LocationLogRepository locationLogRepository;
    private final UserService userService;
    private final RoutineAnomalyDetector routineAnomalyDetector;
    private final SafetyCheckService safetyCheckService;
    private final AlertService alertService;

    public LocationLogService(LocationLogRepository locationLogRepository,
                              UserService userService,
                              RoutineAnomalyDetector routineAnomalyDetector,
                              SafetyCheckService safetyCheckService,
                              AlertService alertService) {
        this.locationLogRepository = locationLogRepository;
        this.userService = userService;
        this.routineAnomalyDetector = routineAnomalyDetector;
        this.safetyCheckService = safetyCheckService;
        this.alertService = alertService;
    }

    public LocationLog saveLocationLog(Long userId, LocationLog locationLog) {
        User user = userService.getUserById(userId);
        locationLog.setUser(user);
        if (locationLog.getLogTime() == null) {
            locationLog.setLogTime(LocalDateTime.now());
        }

        LocationLog savedLog = locationLogRepository.save(locationLog);
        int riskScore = routineAnomalyDetector.calculateRiskScore(user, savedLog);
        String riskReason = routineAnomalyDetector.detectDeviationReason(user, savedLog);

        if (riskScore >= 31) {
            Alert alert = null;
            if (riskScore >= 61) {
                alert = alertService.createAlert(user, savedLog, riskScore, riskReason, riskScore >= 81 ? "CRITICAL" : "HIGH");
            }
            SafetyCheck safetyCheck = safetyCheckService.createSafetyCheck(user, riskScore, riskReason, alert);
            if (alert != null) {
                safetyCheck.setLinkedAlert(alert);
            }
        }

        return savedLog;
    }

    public List<LocationLog> getLocationHistory(Long userId) {
        return locationLogRepository.findByUserIdOrderByLogTimeDesc(userId);
    }

    public List<LocationLog> getRecentLocationLogs() {
        return locationLogRepository.findTop5ByOrderByLogTimeDesc();
    }

    public long countLocationLogsForUser(Long userId) {
        return locationLogRepository.countByUserId(userId);
    }
}
