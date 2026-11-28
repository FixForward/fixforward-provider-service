package com.fixforward.provider.dto;

import java.time.Instant;
import java.util.UUID;

public class TechnicianResponse {

    private UUID id;
    private UUID providerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public TechnicianResponse(
            UUID id,
            UUID providerId,
            String firstName,
            String lastName,
            String email,
            String phone,
            boolean active,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.providerId = providerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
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

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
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