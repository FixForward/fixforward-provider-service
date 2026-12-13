package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.*;
import com.fixforward.provider.domain.enums.AvailabilityExceptionType;
import com.fixforward.provider.dto.MatchingProviderResponse;
import com.fixforward.provider.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
public class ProviderMatchingQueryService {
    private final ProviderRepository providerRepository;
    private final ProviderSupportedProductCategoryRepository categoryRepository;
    private final ProviderServiceAreaRepository serviceAreaRepository;
    private final TechnicianRepository technicianRepository;
    private final TechnicianSkillRepository skillRepository;
    private final TechnicianAvailabilitySettingsRepository settingsRepository;
    private final TechnicianWeeklyAvailabilityRepository weeklyRepository;
    private final TechnicianAvailabilityExceptionRepository exceptionRepository;
    private final TechnicianAvailabilityExceptionIntervalRepository intervalRepository;

    public ProviderMatchingQueryService(
            ProviderRepository providerRepository,
            ProviderSupportedProductCategoryRepository categoryRepository,
            ProviderServiceAreaRepository serviceAreaRepository,
            TechnicianRepository technicianRepository,
            TechnicianSkillRepository skillRepository,
            TechnicianAvailabilitySettingsRepository settingsRepository,
            TechnicianWeeklyAvailabilityRepository weeklyRepository,
            TechnicianAvailabilityExceptionRepository exceptionRepository,
            TechnicianAvailabilityExceptionIntervalRepository intervalRepository) {
        this.providerRepository = providerRepository;
        this.categoryRepository = categoryRepository;
        this.serviceAreaRepository = serviceAreaRepository;
        this.technicianRepository = technicianRepository;
        this.skillRepository = skillRepository;
        this.settingsRepository = settingsRepository;
        this.weeklyRepository = weeklyRepository;
        this.exceptionRepository = exceptionRepository;
        this.intervalRepository = intervalRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchingProviderResponse> findCandidates(
            UUID productCategoryId,
            String city,
            String state,
            String postalCode,
            Instant requestedAppointmentStart,
            Instant requestedAppointmentEnd) {
        if (productCategoryId == null || blank(city) || blank(state)
                || requestedAppointmentStart == null || requestedAppointmentEnd == null
                || !requestedAppointmentEnd.isAfter(requestedAppointmentStart)) {
            throw new IllegalArgumentException(
                    "productCategoryId, city, state and a valid requested appointment window are required.");
        }

        return providerRepository.findAll().stream()
                .filter(provider -> categoryRepository
                        .existsByProvider_IdAndProductCategoryId(
                                provider.getId(), productCategoryId))
                .filter(provider -> serviceAreaRepository.findAllByProvider_Id(provider.getId())
                        .stream().anyMatch(area -> area.isActive()
                                && area.getCity().equalsIgnoreCase(city.trim())
                                && area.getState().equalsIgnoreCase(state.trim())
                                && (blank(postalCode) || area.getPostalCode() == null
                                    || area.getPostalCode().equalsIgnoreCase(postalCode.trim()))))
                .map(provider -> new MatchingProviderResponse(
                        provider.getId(),
                        provider.getBusinessName(),
                        provider.isActive(),
                        provider.getVerificationStatus().name(),
                        categoryRepository.findAllByProvider_Id(provider.getId()).stream()
                                .map(ProviderSupportedProductCategory::getProductCategoryId)
                                .toList(),
                        serviceAreaRepository.findAllByProvider_Id(provider.getId()).stream()
                                .map(area -> new MatchingProviderResponse.ServiceArea(
                                        area.getCity(), area.getState(), area.getPostalCode(), area.isActive()))
                                .toList(),
                        technicianRepository.findAllByProvider_Id(provider.getId()).stream()
                                .map(technician -> toTechnician(
                                        technician, requestedAppointmentStart, requestedAppointmentEnd))
                                .toList(),
                        null))
                .toList();
    }

    private MatchingProviderResponse.Technician toTechnician(
            Technician technician, Instant requestedAppointmentStart, Instant requestedAppointmentEnd) {
        List<MatchingProviderResponse.Skill> skills =
                skillRepository.findAllByTechnician_Id(technician.getId()).stream()
                        .map(skill -> new MatchingProviderResponse.Skill(
                                skill.getSkillName(),
                                skill.getExpertiseLevel().name(),
                                skill.getYearsExperience() == null ? 0 : skill.getYearsExperience()))
                        .toList();

        TechnicianAvailabilitySettings settings =
                settingsRepository.findById(technician.getId()).orElse(null);
        String timezone = settings == null ? null : settings.getTimezone();
        boolean available = false;
        if (technician.isActive() && timezone != null && !timezone.isBlank()) {
            try {
                available = isAvailableForWindow(technician.getId(), requestedAppointmentStart,
                        requestedAppointmentEnd, ZoneId.of(timezone));
            } catch (DateTimeException ignored) {
                // Invalid persisted timezone data fails closed.
            }
        }

        return new MatchingProviderResponse.Technician(
                technician.getId(), technician.isActive(), skills, available,
                requestedAppointmentStart, requestedAppointmentEnd, timezone);
    }

    private boolean isAvailableForWindow(
            UUID technicianId, Instant start, Instant end, ZoneId zoneId) {
        ZonedDateTime localStart = start.atZone(zoneId);
        ZonedDateTime localEnd = end.atZone(zoneId);
        if (!localStart.toLocalDate().equals(localEnd.toLocalDate())) return false;

        LocalDate date = localStart.toLocalDate();
        LocalTime startTime = localStart.toLocalTime();
        LocalTime endTime = localEnd.toLocalTime();
        if (!endTime.isAfter(startTime)) return false;

        TechnicianAvailabilityException exception = exceptionRepository
                .findByTechnician_IdAndExceptionDate(technicianId, date)
                .orElse(null);
        if (exception != null) {
            if (exception.getExceptionType() == AvailabilityExceptionType.UNAVAILABLE) {
                return false;
            }
            if (exception.getExceptionType() == AvailabilityExceptionType.CUSTOM_HOURS) {
                return intervalRepository.findAllByAvailabilityException_Id(exception.getId())
                        .stream().anyMatch(interval ->
                                !startTime.isBefore(interval.getStartTime())
                                && !endTime.isAfter(interval.getEndTime()));
            }
        }

        int isoDayOfWeek = date.getDayOfWeek().getValue();
        return weeklyRepository.findAllByTechnician_IdAndDayOfWeek(
                        technicianId, isoDayOfWeek)
                .stream().anyMatch(interval ->
                        !startTime.isBefore(interval.getStartTime())
                                && !endTime.isAfter(interval.getEndTime()));
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
