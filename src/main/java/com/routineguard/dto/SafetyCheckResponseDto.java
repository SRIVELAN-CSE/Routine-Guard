package com.routineguard.dto;

import jakarta.validation.constraints.NotBlank;

public class SafetyCheckResponseDto {

    private Long safetyCheckId;

    @NotBlank
    private String response;

    public Long getSafetyCheckId() {
        return safetyCheckId;
    }

    public void setSafetyCheckId(Long safetyCheckId) {
        this.safetyCheckId = safetyCheckId;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }
}
