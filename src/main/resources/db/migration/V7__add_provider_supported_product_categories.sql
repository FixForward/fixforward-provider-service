-- R3.5: Product category support is an explicit provider-owned relationship.
-- Product category identifiers are owned by Product Service; no cross-service FK is created.
CREATE TABLE provider_supported_product_categories (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    product_category_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_provider_supported_product_categories_provider
        FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE,
    CONSTRAINT uk_provider_supported_product_category
        UNIQUE (provider_id, product_category_id)
);

CREATE INDEX idx_provider_supported_product_categories_category
    ON provider_supported_product_categories(product_category_id);
