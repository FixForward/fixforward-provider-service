package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.TechnicianAvailabilityException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TechnicianAvailabilityExceptionRepository
        extends JpaRepository<TechnicianAvailabilityException, UUID> {

    List<TechnicianAvailabilityException> findAllByTechnician_Id(
            UUID technicianId);

    Optional<TechnicianAvailabilityException> findByTechnician_IdAndExceptionDate(
            UUID technicianId,
            LocalDate exceptionDate);
}