package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.AvailabilityExceptionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class TechnicianAvailabilityExceptionRequest {

    @NotNull
    private LocalDate exceptionDate;

    @NotNull
    private AvailabilityExceptionType exceptionType;

    @NotNull
    @Valid
    private List<TechnicianAvailabilityExceptionIntervalRequest> intervals;

    public LocalDate getExceptionDate() {
        return exceptionDate;
    }

    public AvailabilityExceptionType getExceptionType() {
        return exceptionType;
    }

    public List<TechnicianAvailabilityExceptionIntervalRequest> getIntervals() {
        return intervals;
    }
}