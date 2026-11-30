CREATE TABLE provider_service_areas (
    id UUID PRIMARY KEY,
    provider_id UUID NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_provider_service_areas_provider
        FOREIGN KEY (provider_id)
        REFERENCES providers(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_provider_service_areas_provider_id
    ON provider_service_areas(provider_id);

CREATE UNIQUE INDEX uq_provider_service_area_location
    ON provider_service_areas (
        provider_id,
        LOWER(city),
        LOWER(state),
        COALESCE(LOWER(postal_code), '')
    );