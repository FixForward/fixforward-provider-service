package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.AvailabilityExceptionType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class TechnicianAvailabilityExceptionResponse {

    private UUID id;
    private LocalDate exceptionDate;
    private AvailabilityExceptionType exceptionType;
    private List<Interval> intervals;

    public TechnicianAvailabilityExceptionResponse(
            UUID id,
            LocalDate exceptionDate,
            AvailabilityExceptionType exceptionType,
            List<Interval> intervals) {
        this.id = id;
        this.exceptionDate = exceptionDate;
        this.exceptionType = exceptionType;
        this.intervals = intervals;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getExceptionDate() {
        return exceptionDate;
    }

    public AvailabilityExceptionType getExceptionType() {
        return exceptionType;
    }

    public List<Interval> getIntervals() {
        return intervals;
    }

    public static class Interval {

        private LocalTime startTime;
        private LocalTime endTime;

        public Interval(LocalTime startTime, LocalTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }
    }
}