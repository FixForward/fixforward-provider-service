package com.fixforward.provider.repository;

import com.fixforward.provider.domain.entity.TechnicianSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TechnicianSkillRepository
        extends JpaRepository<TechnicianSkill, UUID> {

    List<TechnicianSkill> findAllByTechnician_Id(UUID technicianId);

    Optional<TechnicianSkill> findByIdAndTechnician_Id(
            UUID skillId,
            UUID technicianId);

    boolean existsByTechnician_IdAndSkillNameIgnoreCase(
            UUID technicianId,
            String skillName);
}
