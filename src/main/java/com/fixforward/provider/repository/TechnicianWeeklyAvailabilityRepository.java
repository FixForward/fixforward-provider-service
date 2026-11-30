package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.TechnicianWeeklyAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TechnicianWeeklyAvailabilityRepository
        extends JpaRepository<TechnicianWeeklyAvailability, UUID> {

    List<TechnicianWeeklyAvailability> findAllByTechnician_Id(
            UUID technicianId);

    List<TechnicianWeeklyAvailability> findAllByTechnician_IdAndDayOfWeek(
            UUID technicianId,
            Integer dayOfWeek);

    void deleteAllByTechnician_Id(UUID technicianId);
}