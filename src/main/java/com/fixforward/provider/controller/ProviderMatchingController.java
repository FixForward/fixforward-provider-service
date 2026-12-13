package com.fixforward.provider.controller;

import com.fixforward.provider.dto.MatchingProviderResponse;
import com.fixforward.provider.service.ProviderMatchingQueryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/matching")
public class ProviderMatchingController {
    private final ProviderMatchingQueryService matchingQueryService;

    public ProviderMatchingController(ProviderMatchingQueryService matchingQueryService) {
        this.matchingQueryService = matchingQueryService;
    }

    @GetMapping("/providers")
    public List<MatchingProviderResponse> findMatchingProviders(
            @RequestParam UUID productCategoryId,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam(required = false) String postalCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant requestedAppointmentStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant requestedAppointmentEnd) {
        return matchingQueryService.findCandidates(
                productCategoryId, city, state, postalCode,
                requestedAppointmentStart, requestedAppointmentEnd);
    }
}
