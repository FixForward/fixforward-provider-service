package com.fixforward.provider.controller;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import com.fixforward.provider.dto.NotificationContactResponse;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.TechnicianRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/** Internal, least-privilege contact lookup for Notification Service. */
@RestController
@RequestMapping("/internal/v1/notifications")
public class NotificationContactController {
    private final ProviderRepository providers;
    private final TechnicianRepository technicians;

    public NotificationContactController(
            ProviderRepository providers, TechnicianRepository technicians) {
        this.providers = providers;
        this.technicians = technicians;
    }

    @GetMapping("/providers/{providerId}/contact")
    public NotificationContactResponse providerContact(@PathVariable UUID providerId) {
        Provider provider = providers.findById(providerId)
                .filter(Provider::isActive)
                .filter(p -> p.getVerificationStatus() == ProviderVerificationStatus.VERIFIED)
                .filter(p -> p.getEmail() != null && !p.getEmail().isBlank())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active verified provider contact not found"));
        return new NotificationContactResponse(provider.getId(), provider.getId(), provider.getEmail());
    }

    @GetMapping("/technicians/{technicianId}/contact")
    public NotificationContactResponse technicianContact(@PathVariable UUID technicianId) {
        Technician technician = technicians.findById(technicianId)
                .filter(Technician::isActive)
                .filter(t -> t.getProvider().isActive())
                .filter(t -> t.getProvider().getVerificationStatus() == ProviderVerificationStatus.VERIFIED)
                .filter(t -> t.getEmail() != null && !t.getEmail().isBlank())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active technician contact not found"));
        return new NotificationContactResponse(
                technician.getId(), technician.getProvider().getId(), technician.getEmail());
    }
}
