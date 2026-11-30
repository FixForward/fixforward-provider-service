package com.fixforward.provider.dto;

import java.time.LocalTime;

public class TechnicianWeeklyAvailabilityIntervalResponse {

    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    public TechnicianWeeklyAvailabilityIntervalResponse(
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}