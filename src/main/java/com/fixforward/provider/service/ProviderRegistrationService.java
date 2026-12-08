package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.dto.ProviderProfileResponse;
import com.fixforward.provider.dto.ProviderProfileUpdateRequest;
import com.fixforward.provider.dto.ProviderRegistrationRequest;
import com.fixforward.provider.repository.ProviderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ProviderRegistrationService {

    private final ProviderRepository providerRepository;

    public ProviderRegistrationService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    @Transactional
    public Provider registerProvider(ProviderRegistrationRequest request) {

        Provider provider = new Provider(
                request.getBusinessName(),
                request.getOwnerName(),
                request.getEmail(),
                request.getPhone(),
                request.getDescription(),
                request.getAddressLine(),
                request.getCity(),
                request.getState(),
                request.getPostalCode()
        );

        return providerRepository.save(provider);
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse getProviderProfileByEmail(String authenticatedEmail) {
        if (authenticatedEmail == null || authenticatedEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated provider email is missing");
        }
        Provider provider = providerRepository.findByEmailIgnoreCase(authenticatedEmail.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider profile not found"));
        return mapToProfileResponse(provider);
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse getProviderProfile(UUID providerId) {

        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found with ID: " + providerId));

        return mapToProfileResponse(provider);
    }

    @Transactional
    public ProviderProfileResponse updateProviderProfile(
            UUID providerId,
            ProviderProfileUpdateRequest request) {

        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found with ID: " + providerId));

        provider.setBusinessName(request.getBusinessName());
        provider.setOwnerName(request.getOwnerName());
        provider.setEmail(request.getEmail());
        provider.setPhone(request.getPhone());
        provider.setDescription(request.getDescription());
        provider.setAddressLine(request.getAddressLine());
        provider.setCity(request.getCity());
        provider.setState(request.getState());
        provider.setPostalCode(request.getPostalCode());

        Provider updatedProvider = providerRepository.save(provider);

        return mapToProfileResponse(updatedProvider);
    }

    private ProviderProfileResponse mapToProfileResponse(Provider provider) {

        return new ProviderProfileResponse(
                provider.getId(),
                provider.getBusinessName(),
                provider.getOwnerName(),
                provider.getEmail(),
                provider.getPhone(),
                provider.getDescription(),
                provider.getAddressLine(),
                provider.getCity(),
                provider.getState(),
                provider.getPostalCode(),
                provider.getVerificationStatus(),
                provider.isActive(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }
}