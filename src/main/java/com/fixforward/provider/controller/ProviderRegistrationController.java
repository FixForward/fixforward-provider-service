package com.fixforward.provider.controller;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.dto.ProviderProfileResponse;
import com.fixforward.provider.dto.ProviderProfileUpdateRequest;
import com.fixforward.provider.dto.ProviderRegistrationRequest;
import com.fixforward.provider.service.ProviderRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

@RestController
@RequestMapping("/api/providers")
public class ProviderRegistrationController {

    private final ProviderRegistrationService providerRegistrationService;

    public ProviderRegistrationController(
            ProviderRegistrationService providerRegistrationService) {
        this.providerRegistrationService = providerRegistrationService;
    }

    @PreAuthorize("@providerAuthorization.canRegisterProvider(#p0.email)")
    @PostMapping
    public ResponseEntity<Provider> registerProvider(
            @Valid @RequestBody ProviderRegistrationRequest request) {

        Provider registeredProvider =
                providerRegistrationService.registerProvider(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProvider);
    }

    @PreAuthorize("hasRole('PROVIDER')")
    @GetMapping("/me")
    public ResponseEntity<ProviderIdentityResponse> getMyProviderProfile(
            @AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(
                new ProviderIdentityResponse(providerRegistrationService.getProviderIdByEmail(jwt.getSubject())));
    }

    public record ProviderIdentityResponse(UUID providerId) {}

    @GetMapping("/{id}")
    public ResponseEntity<ProviderProfileResponse> getProviderProfile(
            @PathVariable UUID id) {

        ProviderProfileResponse profile =
                providerRegistrationService.getProviderProfile(id);

        return ResponseEntity.ok(profile);
    }

    @PreAuthorize("@providerAuthorization.isOwner(#p0)")
    @PutMapping("/{id}")
    public ResponseEntity<ProviderProfileResponse> updateProviderProfile(
            @PathVariable UUID id,
            @Valid @RequestBody ProviderProfileUpdateRequest request) {

        ProviderProfileResponse updatedProfile =
                providerRegistrationService.updateProviderProfile(id, request);

        return ResponseEntity.ok(updatedProfile);
    }
}