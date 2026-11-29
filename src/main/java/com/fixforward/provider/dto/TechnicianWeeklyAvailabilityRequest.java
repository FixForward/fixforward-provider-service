package com.fixforward.provider.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class TechnicianWeeklyAvailabilityRequest {

    @NotNull
    @Valid
    private List<TechnicianWeeklyAvailabilityIntervalRequest> intervals;

    public List<TechnicianWeeklyAvailabilityIntervalRequest> getIntervals() {
        return intervals;
    }
}