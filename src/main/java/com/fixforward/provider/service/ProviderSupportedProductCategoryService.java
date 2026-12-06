package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.ProviderSupportedProductCategory;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.ProviderSupportedProductCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProviderSupportedProductCategoryService {
    private final ProviderRepository providerRepository;
    private final ProviderSupportedProductCategoryRepository categoryRepository;

    public ProviderSupportedProductCategoryService(
            ProviderRepository providerRepository,
            ProviderSupportedProductCategoryRepository categoryRepository) {
        this.providerRepository = providerRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<UUID> getSupportedCategories(UUID providerId) {
        requireProvider(providerId);
        return categoryRepository.findAllByProvider_Id(providerId).stream()
                .map(ProviderSupportedProductCategory::getProductCategoryId)
                .toList();
    }

    @Transactional
    public UUID addSupportedCategory(UUID providerId, UUID productCategoryId) {
        Provider provider = requireProvider(providerId);
        if (categoryRepository.existsByProvider_IdAndProductCategoryId(
                providerId, productCategoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Product category is already supported.");
        }
        categoryRepository.saveAndFlush(
                new ProviderSupportedProductCategory(provider, productCategoryId));
        return productCategoryId;
    }

    @Transactional
    public void removeSupportedCategory(UUID providerId, UUID productCategoryId) {
        requireProvider(providerId);
        if (!categoryRepository.existsByProvider_IdAndProductCategoryId(
                providerId, productCategoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Supported product category not found.");
        }
        categoryRepository.deleteByProvider_IdAndProductCategoryId(
                providerId, productCategoryId);
    }

    private Provider requireProvider(UUID providerId) {
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found."));
    }
}
