package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.TechnicianAvailabilityExceptionInterval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TechnicianAvailabilityExceptionIntervalRepository
        extends JpaRepository<TechnicianAvailabilityExceptionInterval, UUID> {

    List<TechnicianAvailabilityExceptionInterval>
            findAllByAvailabilityException_Id(UUID exceptionId);

    void deleteAllByAvailabilityException_Id(UUID exceptionId);
}