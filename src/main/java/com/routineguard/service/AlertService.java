package com.routineguard.service;

import com.routineguard.entity.Alert;
import com.routineguard.entity.LocationLog;
import com.routineguard.entity.User;
import com.routineguard.repository.AlertRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public Alert createAlert(User user, LocationLog locationLog, int riskScore, String riskReason, String alertType) {
        Alert alert = new Alert();
        alert.setUser(user);
        alert.setLastKnownLocation(locationLog.getLocationName());
        alert.setRiskScore(riskScore);
        alert.setRiskReason(riskReason);
        alert.setAlertTime(LocalDateTime.now());
        alert.setAlertStatus("OPEN");
        alert.setAlertType(alertType);
        return alertRepository.save(alert);
    }

    public Alert createEmergencyAlert(User user, String lastKnownLocation, int riskScore, String riskReason) {
        Alert alert = new Alert();
        alert.setUser(user);
        alert.setLastKnownLocation(lastKnownLocation);
        alert.setRiskScore(riskScore);
        alert.setRiskReason(riskReason);
        alert.setAlertTime(LocalDateTime.now());
        alert.setAlertStatus("EMERGENCY");
        alert.setAlertType("EMERGENCY");
        return alertRepository.save(alert);
    }

    public void closeAlert(Alert alert) {
        alert.setAlertStatus("CLOSED");
        alertRepository.save(alert);
    }

    public List<Alert> getAlertsForUser(Long userId) {
        return alertRepository.findByUserIdOrderByAlertTimeDesc(userId);
    }

    public List<Alert> getRecentAlerts() {
        return alertRepository.findTop10ByOrderByAlertTimeDesc();
    }

    public long countAlerts() {
        return alertRepository.count();
    }

    public long countHighRiskAlerts() {
        return alertRepository.countByAlertStatusIn(Arrays.asList("OPEN", "EMERGENCY"));
    }
}
