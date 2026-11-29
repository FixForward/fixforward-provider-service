package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import jakarta.validation.constraints.NotNull;

public class ProviderVerificationStatusUpdateRequest {

    @NotNull(message = "Verification status is required")
    private ProviderVerificationStatus verificationStatus;

    public ProviderVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(
            ProviderVerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}