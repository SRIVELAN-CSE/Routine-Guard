package com.routineguard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "safety_checks")
public class SafetyCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer riskScore;

    @Column(nullable = false, length = 1000)
    private String riskReason;

    @Column(nullable = false)
    private LocalDateTime requestedTime;

    @Column(nullable = false)
    private String responseStatus;

    private String userResponse;

    private LocalDateTime respondedTime;

    @OneToOne
    @JoinColumn(name = "alert_id")
    private Alert linkedAlert;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskReason() {
        return riskReason;
    }

    public void setRiskReason(String riskReason) {
        this.riskReason = riskReason;
    }

    public LocalDateTime getRequestedTime() {
        return requestedTime;
    }

    public void setRequestedTime(LocalDateTime requestedTime) {
        this.requestedTime = requestedTime;
    }

    public String getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(String responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getUserResponse() {
        return userResponse;
    }

    public void setUserResponse(String userResponse) {
        this.userResponse = userResponse;
    }

    public LocalDateTime getRespondedTime() {
        return respondedTime;
    }

    public void setRespondedTime(LocalDateTime respondedTime) {
        this.respondedTime = respondedTime;
    }

    public Alert getLinkedAlert() {
        return linkedAlert;
    }

    public void setLinkedAlert(Alert linkedAlert) {
        this.linkedAlert = linkedAlert;
    }
}
