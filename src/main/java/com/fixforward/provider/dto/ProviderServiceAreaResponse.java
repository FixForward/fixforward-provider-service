package com.fixforward.provider.dto;

import java.time.Instant;
import java.util.UUID;

public class ProviderServiceAreaResponse {

    private UUID id;
    private UUID providerId;
    private String city;
    private String state;
    private String postalCode;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public ProviderServiceAreaResponse(
            UUID id,
            UUID providerId,
            String city,
            String state,
            String postalCode,
            boolean active,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.providerId = providerId;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}