package com.fixforward.provider.controller;

import com.fixforward.provider.dto.ProviderServiceAreaRequest;
import com.fixforward.provider.dto.ProviderServiceAreaResponse;
import com.fixforward.provider.service.ProviderServiceAreaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@PreAuthorize("@providerAuthorization.isOwner(#p0)")
@RestController
@RequestMapping("/api/providers/{providerId}/service-areas")
public class ProviderServiceAreaController {

    private final ProviderServiceAreaService providerServiceAreaService;

    public ProviderServiceAreaController(
            ProviderServiceAreaService providerServiceAreaService) {
        this.providerServiceAreaService = providerServiceAreaService;
    }

    @PostMapping
    public ResponseEntity<ProviderServiceAreaResponse> createServiceArea(
            @PathVariable UUID providerId,
            @Valid @RequestBody ProviderServiceAreaRequest request) {

        ProviderServiceAreaResponse response =
                providerServiceAreaService.createServiceArea(
                        providerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProviderServiceAreaResponse>> getServiceAreas(
            @PathVariable UUID providerId) {

        List<ProviderServiceAreaResponse> response =
                providerServiceAreaService.getServiceAreas(providerId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{areaId}")
    public ResponseEntity<ProviderServiceAreaResponse> updateServiceArea(
            @PathVariable UUID providerId,
            @PathVariable UUID areaId,
            @Valid @RequestBody ProviderServiceAreaRequest request) {

        ProviderServiceAreaResponse response =
                providerServiceAreaService.updateServiceArea(
                        providerId, areaId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{areaId}")
    public ResponseEntity<Void> deleteServiceArea(
            @PathVariable UUID providerId,
            @PathVariable UUID areaId) {

        providerServiceAreaService.deleteServiceArea(
                providerId, areaId);

        return ResponseEntity.noContent().build();
    }
}