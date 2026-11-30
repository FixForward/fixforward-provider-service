package com.fixforward.provider.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public class TechnicianAvailabilityExceptionIntervalRequest {

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}