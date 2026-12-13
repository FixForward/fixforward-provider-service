package com.fixforward.provider.service;

import com.fixforward.provider.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderMatchingQueryServiceTest {
    @Mock ProviderRepository providerRepository;
    @Mock ProviderSupportedProductCategoryRepository categoryRepository;
    @Mock ProviderServiceAreaRepository serviceAreaRepository;
    @Mock TechnicianRepository technicianRepository;
    @Mock TechnicianSkillRepository skillRepository;
    @Mock TechnicianAvailabilitySettingsRepository settingsRepository;
    @Mock TechnicianWeeklyAvailabilityRepository weeklyRepository;
    @Mock TechnicianAvailabilityExceptionRepository exceptionRepository;
    @Mock TechnicianAvailabilityExceptionIntervalRepository intervalRepository;

    @InjectMocks ProviderMatchingQueryService service;

    @Test
    void returnsEmptyListWhenNoProvidersAreRegistered() {
        when(providerRepository.findAll()).thenReturn(List.of());

        assertTrue(service.findCandidates(
                UUID.randomUUID(), "Hyderabad", "Telangana", null,
                Instant.parse("2026-12-06T10:00:00Z"),
                Instant.parse("2026-12-06T11:00:00Z")).isEmpty());
        verifyNoInteractions(categoryRepository, serviceAreaRepository,
                technicianRepository, skillRepository, settingsRepository,
                weeklyRepository, exceptionRepository, intervalRepository);
    }

    @Test
    void rejectsIncompleteMatchingQuery() {
        assertThrows(IllegalArgumentException.class, () ->
                service.findCandidates(null, "Hyderabad", "Telangana", null,
                        Instant.parse("2026-12-06T10:00:00Z"),
                        Instant.parse("2026-12-06T11:00:00Z")));
        verifyNoInteractions(providerRepository);
    }
}
