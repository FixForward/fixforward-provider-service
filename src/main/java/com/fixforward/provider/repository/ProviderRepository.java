package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProviderRepository extends JpaRepository<Provider, UUID> {
    java.util.Optional<Provider> findByEmailIgnoreCase(String email);
}