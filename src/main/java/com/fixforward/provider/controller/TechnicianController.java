package com.fixforward.provider.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import com.fixforward.provider.dto.TechnicianStatusUpdateRequest;
import com.fixforward.provider.dto.TechnicianCreateRequest;
import com.fixforward.provider.dto.TechnicianResponse;
import com.fixforward.provider.dto.TechnicianUpdateRequest;
import com.fixforward.provider.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@PreAuthorize("@providerAuthorization.isOwner(#p0)")
@RestController
@RequestMapping("/api/providers/{providerId}/technicians")
public class TechnicianController {

    private final TechnicianService technicianService;

    public TechnicianController(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @PostMapping
    public ResponseEntity<TechnicianResponse> createTechnician(
            @PathVariable UUID providerId,
            @Valid @RequestBody TechnicianCreateRequest request) {

        TechnicianResponse technician =
                technicianService.createTechnician(providerId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(technician);
    }

    @GetMapping
    public ResponseEntity<List<TechnicianResponse>> getTechnicians(
            @PathVariable UUID providerId) {

        List<TechnicianResponse> technicians =
                technicianService.getTechniciansByProvider(providerId);

        return ResponseEntity.ok(technicians);
    }

    @GetMapping("/{technicianId}")
    public ResponseEntity<TechnicianResponse> getTechnician(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId) {

        TechnicianResponse technician =
                technicianService.getTechnician(providerId, technicianId);

        return ResponseEntity.ok(technician);
    }

    @PutMapping("/{technicianId}")
    public ResponseEntity<TechnicianResponse> updateTechnician(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @Valid @RequestBody TechnicianUpdateRequest request) {

        TechnicianResponse updatedTechnician =
                technicianService.updateTechnician(
                        providerId, technicianId, request);

        return ResponseEntity.ok(updatedTechnician);
    }

@PatchMapping("/{technicianId}/status")
public ResponseEntity<TechnicianResponse> updateTechnicianStatus(
        @PathVariable UUID providerId,
        @PathVariable UUID technicianId,
        @RequestBody TechnicianStatusUpdateRequest request) {

    TechnicianResponse updatedTechnician =
            technicianService.updateTechnicianStatus(
                    providerId,
                    technicianId,
                    request.isActive());

    return ResponseEntity.ok(updatedTechnician);
}
}