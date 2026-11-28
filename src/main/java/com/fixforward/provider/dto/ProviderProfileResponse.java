package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.ProviderVerificationStatus;

import java.time.Instant;
import java.util.UUID;

public class ProviderProfileResponse {

    private UUID id;
    private String businessName;
    private String ownerName;
    private String email;
    private String phone;
    private String description;
    private String addressLine;
    private String city;
    private String state;
    private String postalCode;
    private ProviderVerificationStatus verificationStatus;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public ProviderProfileResponse(
            UUID id,
            String businessName,
            String ownerName,
            String email,
            String phone,
            String description,
            String addressLine,
            String city,
            String state,
            String postalCode,
            ProviderVerificationStatus verificationStatus,
            boolean active,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.businessName = businessName;
        this.ownerName = ownerName;
        this.email = email;
        this.phone = phone;
        this.description = description;
        this.addressLine = addressLine;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.verificationStatus = verificationStatus;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getAddressLine() {
        return addressLine;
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

    public ProviderVerificationStatus getVerificationStatus() {
        return verificationStatus;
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
