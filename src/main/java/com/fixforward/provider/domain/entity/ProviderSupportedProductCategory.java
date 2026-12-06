package com.fixforward.provider.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "provider_supported_product_categories",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_provider_supported_product_category",
                columnNames = {"provider_id", "product_category_id"}))
public class ProviderSupportedProductCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @Column(name = "product_category_id", nullable = false)
    private UUID productCategoryId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProviderSupportedProductCategory() {}

    public ProviderSupportedProductCategory(Provider provider, UUID productCategoryId) {
        if (provider == null || productCategoryId == null) {
            throw new IllegalArgumentException("Provider and product category are required.");
        }
        this.provider = provider;
        this.productCategoryId = productCategoryId;
    }

    @PrePersist
    protected void onCreate() { createdAt = Instant.now(); }

    public UUID getId() { return id; }
    public Provider getProvider() { return provider; }
    public UUID getProductCategoryId() { return productCategoryId; }
    public Instant getCreatedAt() { return createdAt; }
}
