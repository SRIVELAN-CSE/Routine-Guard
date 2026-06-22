package com.routineguard.service;

import com.routineguard.dto.DashboardStatsDto;
import com.routineguard.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserService userService;
    private final RoutineService routineService;
    private final AlertService alertService;
    private final LocationLogService locationLogService;
    private final SafetyCheckService safetyCheckService;

    public AdminService(UserService userService,
                        RoutineService routineService,
                        AlertService alertService,
                        LocationLogService locationLogService,
                        SafetyCheckService safetyCheckService) {
        this.userService = userService;
        this.routineService = routineService;
        this.alertService = alertService;
        this.locationLogService = locationLogService;
        this.safetyCheckService = safetyCheckService;
    }

    public DashboardStatsDto getDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalUsers(userService.getAllUsers().size());
        stats.setTotalRoutines(routineService.countRoutines());
        stats.setTotalAlerts(alertService.countAlerts());
        stats.setHighRiskUsers(countHighRiskUsers());
        stats.setPendingSafetyChecks(safetyCheckService.countPendingSafetyChecks());
        stats.setRecentLocationLogs(locationLogService.getRecentLocationLogs());
        stats.setPendingSafetyCheckList(safetyCheckService.getPendingSafetyChecks());
        return stats;
    }

    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    private long countHighRiskUsers() {
        return alertService.getRecentAlerts().stream()
                .filter(alert -> alert.getRiskScore() >= 61)
                .map(alert -> alert.getUser().getId())
                .distinct()
                .count();
    }
}
