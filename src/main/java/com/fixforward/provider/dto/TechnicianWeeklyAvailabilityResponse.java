package com.fixforward.provider.dto;

import java.util.List;

public class TechnicianWeeklyAvailabilityResponse {

    private List<TechnicianWeeklyAvailabilityIntervalResponse> intervals;

    public TechnicianWeeklyAvailabilityResponse(
            List<TechnicianWeeklyAvailabilityIntervalResponse> intervals) {
        this.intervals = intervals;
    }

    public List<TechnicianWeeklyAvailabilityIntervalResponse> getIntervals() {
        return intervals;
    }
}