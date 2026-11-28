package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.dto.ProviderRegistrationRequest;
import com.fixforward.provider.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}