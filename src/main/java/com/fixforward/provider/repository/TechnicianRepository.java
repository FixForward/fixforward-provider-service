package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TechnicianRepository extends JpaRepository<Technician, UUID> {

    List<Technician> findAllByProvider_Id(UUID providerId);

    Optional<Technician> findByIdAndProvider_Id(UUID technicianId, UUID providerId);
}