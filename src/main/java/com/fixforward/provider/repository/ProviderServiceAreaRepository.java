package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.ProviderServiceArea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProviderServiceAreaRepository
        extends JpaRepository<ProviderServiceArea, UUID> {

    List<ProviderServiceArea> findAllByProvider_Id(UUID providerId);

    Optional<ProviderServiceArea> findByIdAndProvider_Id(
            UUID areaId,
            UUID providerId);

    boolean existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
            UUID providerId,
            String city,
            String state,
            String postalCode);
}