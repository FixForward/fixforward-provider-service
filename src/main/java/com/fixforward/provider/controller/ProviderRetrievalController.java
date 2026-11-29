package com.fixforward.provider.controller;

import com.fixforward.provider.service.ProviderRetrievalService;
import org.springframework.web.bind.annotation.GetMapping;
import com.fixforward.provider.dto.ProviderProfileResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
public class ProviderRetrievalController {

    private final ProviderRetrievalService providerRetrievalService;

    public ProviderRetrievalController(
            ProviderRetrievalService providerRetrievalService) {
        this.providerRetrievalService = providerRetrievalService;
    }

    @GetMapping
    public List<ProviderProfileResponse> getAllProviders() {
        return providerRetrievalService.getAllProviders();
    }
}