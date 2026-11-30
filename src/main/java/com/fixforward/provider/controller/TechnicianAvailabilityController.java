package com.fixforward.provider.controller;

import com.fixforward.provider.dto.TechnicianAvailabilitySettingsRequest;
import com.fixforward.provider.dto.TechnicianAvailabilitySettingsResponse;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityRequest;
import com.fixforward.provider.dto.TechnicianWeeklyAvailabilityResponse;
import com.fixforward.provider.dto.TechnicianAvailabilityExceptionRequest;
import com.fixforward.provider.dto.TechnicianAvailabilityExceptionResponse;
import com.fixforward.provider.service.TechnicianAvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@PreAuthorize("@providerAuthorization.isOwner(#p0)")
@RestController
@RequestMapping("/api/providers/{providerId}/technicians/{technicianId}/availability")
public class TechnicianAvailabilityController {

    private final TechnicianAvailabilityService availabilityService;

    public TechnicianAvailabilityController(
            TechnicianAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    // ============================================================
    // SETTINGS
    // ============================================================

    @PutMapping("/settings")
    public ResponseEntity<TechnicianAvailabilitySettingsResponse> updateSettings(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @Valid @RequestBody TechnicianAvailabilitySettingsRequest request) {

        TechnicianAvailabilitySettingsResponse response =
                availabilityService.updateSettings(
                        providerId, technicianId, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/settings")
    public ResponseEntity<TechnicianAvailabilitySettingsResponse> getSettings(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId) {

        TechnicianAvailabilitySettingsResponse response =
                availabilityService.getSettings(providerId, technicianId);

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // WEEKLY AVAILABILITY
    // ============================================================

    @GetMapping("/weekly")
    public ResponseEntity<TechnicianWeeklyAvailabilityResponse> getWeeklyAvailability(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId) {

        TechnicianWeeklyAvailabilityResponse response =
                availabilityService.getWeeklyAvailability(
                        providerId, technicianId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/weekly")
    public ResponseEntity<TechnicianWeeklyAvailabilityResponse> replaceWeeklyAvailability(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @Valid @RequestBody TechnicianWeeklyAvailabilityRequest request) {

        TechnicianWeeklyAvailabilityResponse response =
                availabilityService.replaceWeeklyAvailability(
                        providerId, technicianId, request);

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DATE-SPECIFIC EXCEPTIONS
    // ============================================================

    @GetMapping("/exceptions")
    public ResponseEntity<List<TechnicianAvailabilityExceptionResponse>> getExceptions(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId) {

        List<TechnicianAvailabilityExceptionResponse> response =
                availabilityService.getExceptions(providerId, technicianId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/exceptions")
    public ResponseEntity<TechnicianAvailabilityExceptionResponse> replaceException(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @Valid @RequestBody TechnicianAvailabilityExceptionRequest request) {

        TechnicianAvailabilityExceptionResponse response =
                availabilityService.replaceException(
                        providerId, technicianId, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/exceptions/{exceptionId}")
    public ResponseEntity<Void> deleteException(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @PathVariable UUID exceptionId) {

        availabilityService.deleteException(
                providerId, technicianId, exceptionId);

        return ResponseEntity.noContent().build();
    }
}