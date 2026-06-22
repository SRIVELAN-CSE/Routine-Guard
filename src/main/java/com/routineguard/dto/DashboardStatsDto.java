package com.routineguard.dto;

import java.util.List;

public class DashboardStatsDto {

    private long totalUsers;
    private long totalRoutines;
    private long totalAlerts;
    private long highRiskUsers;
    private long pendingSafetyChecks;
    private List<?> recentLocationLogs;
    private List<?> pendingSafetyCheckList;

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalRoutines() {
        return totalRoutines;
    }

    public void setTotalRoutines(long totalRoutines) {
        this.totalRoutines = totalRoutines;
    }

    public long getTotalAlerts() {
        return totalAlerts;
    }

    public void setTotalAlerts(long totalAlerts) {
        this.totalAlerts = totalAlerts;
    }

    public long getHighRiskUsers() {
        return highRiskUsers;
    }

    public void setHighRiskUsers(long highRiskUsers) {
        this.highRiskUsers = highRiskUsers;
    }

    public long getPendingSafetyChecks() {
        return pendingSafetyChecks;
    }

    public void setPendingSafetyChecks(long pendingSafetyChecks) {
        this.pendingSafetyChecks = pendingSafetyChecks;
    }

    public List<?> getRecentLocationLogs() {
        return recentLocationLogs;
    }

    public void setRecentLocationLogs(List<?> recentLocationLogs) {
        this.recentLocationLogs = recentLocationLogs;
    }

    public List<?> getPendingSafetyCheckList() {
        return pendingSafetyCheckList;
    }

    public void setPendingSafetyCheckList(List<?> pendingSafetyCheckList) {
        this.pendingSafetyCheckList = pendingSafetyCheckList;
    }
}
