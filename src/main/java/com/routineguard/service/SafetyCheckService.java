package com.routineguard.service;

import com.routineguard.entity.Alert;
import com.routineguard.entity.SafetyCheck;
import com.routineguard.entity.User;
import com.routineguard.repository.SafetyCheckRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SafetyCheckService {

    private final SafetyCheckRepository safetyCheckRepository;
    private final AlertService alertService;

    public SafetyCheckService(SafetyCheckRepository safetyCheckRepository, AlertService alertService) {
        this.safetyCheckRepository = safetyCheckRepository;
        this.alertService = alertService;
    }

    public SafetyCheck createSafetyCheck(User user, int riskScore, String riskReason, Alert linkedAlert) {
        SafetyCheck safetyCheck = new SafetyCheck();
        safetyCheck.setUser(user);
        safetyCheck.setRiskScore(riskScore);
        safetyCheck.setRiskReason(riskReason);
        safetyCheck.setRequestedTime(LocalDateTime.now());
        safetyCheck.setResponseStatus("PENDING");
        safetyCheck.setLinkedAlert(linkedAlert);
        return safetyCheckRepository.save(safetyCheck);
    }

    public SafetyCheck respondToSafetyCheck(Long safetyCheckId, String response) {
        SafetyCheck safetyCheck = safetyCheckRepository.findById(safetyCheckId)
                .orElseThrow(() -> new IllegalArgumentException("Safety check not found"));
        safetyCheck.setUserResponse(response);
        safetyCheck.setRespondedTime(LocalDateTime.now());

        if ("SAFE".equalsIgnoreCase(response)) {
            safetyCheck.setResponseStatus("RESOLVED");
            if (safetyCheck.getLinkedAlert() != null) {
                alertService.closeAlert(safetyCheck.getLinkedAlert());
            }
        } else if ("NEED_HELP".equalsIgnoreCase(response) || "NEED HELP".equalsIgnoreCase(response)) {
            safetyCheck.setResponseStatus("ESCALATED");
            Alert emergencyAlert = alertService.createEmergencyAlert(
                    safetyCheck.getUser(),
                    safetyCheck.getLinkedAlert() != null ? safetyCheck.getLinkedAlert().getLastKnownLocation() : "Unknown",
                    safetyCheck.getRiskScore(),
                    safetyCheck.getRiskReason()
            );
            safetyCheck.setLinkedAlert(emergencyAlert);
        } else {
            safetyCheck.setResponseStatus("PENDING");
        }

        return safetyCheckRepository.save(safetyCheck);
    }

    public List<SafetyCheck> getSafetyChecksByUser(Long userId) {
        return safetyCheckRepository.findByUserIdOrderByRequestedTimeDesc(userId);
    }

    public List<SafetyCheck> getPendingSafetyChecks() {
        return safetyCheckRepository.findByResponseStatusOrderByRequestedTimeDesc("PENDING");
    }

    public long countPendingSafetyChecks() {
        return safetyCheckRepository.countByResponseStatus("PENDING");
    }
}
