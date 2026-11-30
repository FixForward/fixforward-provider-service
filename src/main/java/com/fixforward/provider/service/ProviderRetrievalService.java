package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.dto.ProviderProfileResponse;
import com.fixforward.provider.repository.ProviderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProviderRetrievalService {

    private final ProviderRepository providerRepository;

    public ProviderRetrievalService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    public ProviderProfileResponse getProviderById(UUID providerId) {

        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"
                ));

        return toResponse(provider);
    }

    public List<ProviderProfileResponse> getAllProviders() {

        return providerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProviderProfileResponse toResponse(Provider provider) {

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