package com.routineguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public class RoutineDto {

    @NotBlank
    private String routineName;

    @NotBlank
    private String expectedPlace;

    @NotNull
    private LocalTime expectedArrivalTime;

    @NotNull
    private LocalTime departureTime;

    private Integer allowedDelayMinutes = 15;

    public String getRoutineName() {
        return routineName;
    }

    public void setRoutineName(String routineName) {
        this.routineName = routineName;
    }

    public String getExpectedPlace() {
        return expectedPlace;
    }

    public void setExpectedPlace(String expectedPlace) {
        this.expectedPlace = expectedPlace;
    }

    public LocalTime getExpectedArrivalTime() {
        return expectedArrivalTime;
    }

    public void setExpectedArrivalTime(LocalTime expectedArrivalTime) {
        this.expectedArrivalTime = expectedArrivalTime;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getAllowedDelayMinutes() {
        return allowedDelayMinutes;
    }

    public void setAllowedDelayMinutes(Integer allowedDelayMinutes) {
        this.allowedDelayMinutes = allowedDelayMinutes;
    }
}
