package com.fixforward.provider.dto;

public class TechnicianAvailabilitySettingsResponse {

    private String timezone;

    public TechnicianAvailabilitySettingsResponse(String timezone) {
        this.timezone = timezone;
    }

    public String getTimezone() {
        return timezone;
    }
}