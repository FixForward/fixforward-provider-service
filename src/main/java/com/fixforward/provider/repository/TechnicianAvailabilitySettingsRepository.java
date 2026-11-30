package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.TechnicianAvailabilitySettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TechnicianAvailabilitySettingsRepository
        extends JpaRepository<TechnicianAvailabilitySettings, UUID> {
}