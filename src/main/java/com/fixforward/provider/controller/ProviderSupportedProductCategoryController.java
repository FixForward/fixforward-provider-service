package com.fixforward.provider.controller;

import com.fixforward.provider.dto.SupportedProductCategoryRequest;
import com.fixforward.provider.service.ProviderSupportedProductCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@PreAuthorize("@providerAuthorization.isOwner(#p0)")
@RestController
@RequestMapping("/api/providers/{providerId}/supported-product-categories")
public class ProviderSupportedProductCategoryController {
    private final ProviderSupportedProductCategoryService categoryService;

    public ProviderSupportedProductCategoryController(
            ProviderSupportedProductCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<UUID> getCategories(@PathVariable UUID providerId) {
        return categoryService.getSupportedCategories(providerId);
    }

    @PostMapping
    public ResponseEntity<UUID> addCategory(
            @PathVariable UUID providerId,
            @Valid @RequestBody SupportedProductCategoryRequest request) {
        UUID categoryId = categoryService.addSupportedCategory(
                providerId, request.productCategoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryId);
    }

    @DeleteMapping("/{productCategoryId}")
    public ResponseEntity<Void> removeCategory(
            @PathVariable UUID providerId,
            @PathVariable UUID productCategoryId) {
        categoryService.removeSupportedCategory(providerId, productCategoryId);
        return ResponseEntity.noContent().build();
    }
}
