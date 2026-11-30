package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.ProviderServiceArea;
import com.fixforward.provider.dto.ProviderServiceAreaRequest;
import com.fixforward.provider.dto.ProviderServiceAreaResponse;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.ProviderServiceAreaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProviderServiceAreaService {

    private final ProviderRepository providerRepository;
    private final ProviderServiceAreaRepository providerServiceAreaRepository;

    public ProviderServiceAreaService(
            ProviderRepository providerRepository,
            ProviderServiceAreaRepository providerServiceAreaRepository) {

        this.providerRepository = providerRepository;
        this.providerServiceAreaRepository = providerServiceAreaRepository;
    }

    @Transactional
    public ProviderServiceAreaResponse createServiceArea(
            UUID providerId,
            ProviderServiceAreaRequest request) {

        Provider provider = getProvider(providerId);

        String city = normalizeRequired(request.getCity(), "City");
        String state = normalizeRequired(request.getState(), "State");
        String postalCode = normalizeOptional(request.getPostalCode());

        checkDuplicate(providerId, city, state, postalCode);

        ProviderServiceArea serviceArea = new ProviderServiceArea(
                provider,
                city,
                state,
                postalCode
        );

        if (request.getActive() != null) {
            serviceArea.setActive(request.getActive());
        }

        return mapToResponse(
                providerServiceAreaRepository.save(serviceArea));
    }

    @Transactional(readOnly = true)
    public List<ProviderServiceAreaResponse> getServiceAreas(
            UUID providerId) {

        getProvider(providerId);

        return providerServiceAreaRepository
                .findAllByProvider_Id(providerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ProviderServiceAreaResponse updateServiceArea(
            UUID providerId,
            UUID areaId,
            ProviderServiceAreaRequest request) {

        getProvider(providerId);

        ProviderServiceArea serviceArea = getServiceArea(providerId, areaId);

        String city = normalizeRequired(request.getCity(), "City");
        String state = normalizeRequired(request.getState(), "State");
        String postalCode = normalizeOptional(request.getPostalCode());

        boolean locationChanged =
                !serviceArea.getCity().equalsIgnoreCase(city)
                || !serviceArea.getState().equalsIgnoreCase(state)
                || !samePostalCode(serviceArea.getPostalCode(), postalCode);

        if (locationChanged) {
            checkDuplicate(providerId, city, state, postalCode);
        }

        serviceArea.setCity(city);
        serviceArea.setState(state);
        serviceArea.setPostalCode(postalCode);

        if (request.getActive() != null) {
            serviceArea.setActive(request.getActive());
        }

        return mapToResponse(
                providerServiceAreaRepository.save(serviceArea));
    }

    @Transactional
    public void deleteServiceArea(
            UUID providerId,
            UUID areaId) {

        getProvider(providerId);

        ProviderServiceArea serviceArea = getServiceArea(providerId, areaId);

        providerServiceAreaRepository.delete(serviceArea);
    }

    private Provider getProvider(UUID providerId) {
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"));
    }

    private ProviderServiceArea getServiceArea(
            UUID providerId,
            UUID areaId) {

        return providerServiceAreaRepository
                .findByIdAndProvider_Id(areaId, providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service area not found"));
    }

    private void checkDuplicate(
            UUID providerId,
            String city,
            String state,
            String postalCode) {

        boolean duplicate = providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId,
                        city,
                        state,
                        postalCode);

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Service area already exists for provider");
        }
    }

    private String normalizeRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must not be blank");
        }

        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private boolean samePostalCode(String first, String second) {
        if (first == null && second == null) {
            return true;
        }

        if (first == null || second == null) {
            return false;
        }

        return first.equalsIgnoreCase(second);
    }

    private ProviderServiceAreaResponse mapToResponse(
            ProviderServiceArea serviceArea) {

        return new ProviderServiceAreaResponse(
                serviceArea.getId(),
                serviceArea.getProvider().getId(),
                serviceArea.getCity(),
                serviceArea.getState(),
                serviceArea.getPostalCode(),
                serviceArea.isActive(),
                serviceArea.getCreatedAt(),
                serviceArea.getUpdatedAt()
        );
    }
}