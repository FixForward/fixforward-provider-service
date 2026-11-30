package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import com.fixforward.provider.dto.ProviderVerificationStatusResponse;
import com.fixforward.provider.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ProviderVerificationService {

    private final ProviderRepository providerRepository;

    public ProviderVerificationService(
            ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Transactional(readOnly = true)
    public ProviderVerificationStatusResponse getVerificationStatus(
            UUID providerId) {

        Provider provider = getProviderOrThrow(providerId);

        return new ProviderVerificationStatusResponse(
                provider.getId(),
                provider.getVerificationStatus());
    }

    @Transactional
    public ProviderVerificationStatusResponse updateVerificationStatus(
            UUID providerId,
            ProviderVerificationStatus verificationStatus) {

        if (verificationStatus == null) {
            throw new IllegalArgumentException(
                    "Verification status is required");
        }

        Provider provider = getProviderOrThrow(providerId);

        provider.setVerificationStatus(verificationStatus);

        Provider savedProvider = providerRepository.save(provider);

        return new ProviderVerificationStatusResponse(
                savedProvider.getId(),
                savedProvider.getVerificationStatus());
    }

    private Provider getProviderOrThrow(UUID providerId) {
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"));
    }
}