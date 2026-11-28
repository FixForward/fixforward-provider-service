package com.fixforward.provider.controller;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.dto.ProviderRegistrationRequest;
import com.fixforward.provider.service.ProviderRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/providers")
public class ProviderRegistrationController {

    private final ProviderRegistrationService providerRegistrationService;

    public ProviderRegistrationController(
            ProviderRegistrationService providerRegistrationService) {
        this.providerRegistrationService = providerRegistrationService;
    }

    @PostMapping
    public ResponseEntity<Provider> registerProvider(
            @Valid @RequestBody ProviderRegistrationRequest request) {

        Provider registeredProvider =
                providerRegistrationService.registerProvider(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProvider);
    }
}