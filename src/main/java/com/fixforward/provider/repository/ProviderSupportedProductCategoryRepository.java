package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.ProviderSupportedProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProviderSupportedProductCategoryRepository
        extends JpaRepository<ProviderSupportedProductCategory, UUID> {
    List<ProviderSupportedProductCategory> findAllByProvider_Id(UUID providerId);
    boolean existsByProvider_IdAndProductCategoryId(UUID providerId, UUID productCategoryId);
    void deleteByProvider_IdAndProductCategoryId(UUID providerId, UUID productCategoryId);
}
