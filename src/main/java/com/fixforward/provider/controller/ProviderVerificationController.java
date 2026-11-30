package com.fixforward.provider.controller;

import com.fixforward.provider.dto.ProviderVerificationStatusResponse;
import com.fixforward.provider.dto.ProviderVerificationStatusUpdateRequest;
import com.fixforward.provider.service.ProviderVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

@RestController
@RequestMapping("/api/providers/{providerId}/verification")
public class ProviderVerificationController {

    private final ProviderVerificationService providerVerificationService;

    public ProviderVerificationController(
            ProviderVerificationService providerVerificationService) {
        this.providerVerificationService = providerVerificationService;
    }

    @PreAuthorize("@providerAuthorization.isOwner(#p0)")
    @GetMapping
    public ResponseEntity<ProviderVerificationStatusResponse>
    getVerificationStatus(@PathVariable UUID providerId) {

        return ResponseEntity.ok(
                providerVerificationService.getVerificationStatus(providerId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<ProviderVerificationStatusResponse>
    updateVerificationStatus(
            @PathVariable UUID providerId,
            @Valid @RequestBody ProviderVerificationStatusUpdateRequest request) {

        return ResponseEntity.ok(
                providerVerificationService.updateVerificationStatus(
                        providerId,
                        request.getVerificationStatus()));
    }
}