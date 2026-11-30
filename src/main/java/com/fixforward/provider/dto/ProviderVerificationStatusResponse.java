package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.ProviderVerificationStatus;

import java.util.UUID;

public class ProviderVerificationStatusResponse {

    private UUID providerId;
    private ProviderVerificationStatus verificationStatus;

    public ProviderVerificationStatusResponse(
            UUID providerId,
            ProviderVerificationStatus verificationStatus) {
        this.providerId = providerId;
        this.verificationStatus = verificationStatus;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public ProviderVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }
}