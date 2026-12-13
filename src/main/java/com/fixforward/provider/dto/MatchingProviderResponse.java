package com.fixforward.provider.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Read-only provider projection for the trusted Matching Service. */
public record MatchingProviderResponse(
        UUID providerId,
        String providerName,
        boolean active,
        String verificationStatus,
        List<UUID> supportedProductCategoryIds,
        List<ServiceArea> serviceAreas,
        List<Technician> technicians,
        Feedback feedback) {

    public record ServiceArea(String city, String state, String postalCode, boolean active) {}
    public record Skill(String name, String expertiseLevel, int yearsExperience) {}
    public record Technician(
            UUID technicianId,
            boolean active,
            List<Skill> skills,
            boolean available,
            Instant requestedAppointmentStart,
            Instant requestedAppointmentEnd,
            String timezone) {}
    public record Feedback(Double averageRating, Integer reviewCount) {}
}
