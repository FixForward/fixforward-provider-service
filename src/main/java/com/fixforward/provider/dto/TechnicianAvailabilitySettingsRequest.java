package com.fixforward.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TechnicianAvailabilitySettingsRequest {

    @NotBlank
    @Size(max = 100)
    private String timezone;

    public String getTimezone() {
        return timezone;
    }
}