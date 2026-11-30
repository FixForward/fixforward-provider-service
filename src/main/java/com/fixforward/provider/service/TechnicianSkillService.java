package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.domain.entity.TechnicianSkill;
import com.fixforward.provider.dto.TechnicianSkillRequest;
import com.fixforward.provider.dto.TechnicianSkillResponse;
import com.fixforward.provider.repository.TechnicianRepository;
import com.fixforward.provider.repository.TechnicianSkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TechnicianSkillService {

    private final TechnicianRepository technicianRepository;
    private final TechnicianSkillRepository technicianSkillRepository;

    public TechnicianSkillService(
            TechnicianRepository technicianRepository,
            TechnicianSkillRepository technicianSkillRepository) {

        this.technicianRepository = technicianRepository;
        this.technicianSkillRepository = technicianSkillRepository;
    }

    @Transactional
    public TechnicianSkillResponse addSkill(
            UUID providerId,
            UUID technicianId,
            TechnicianSkillRequest request) {

        Technician technician = getTechnician(providerId, technicianId);

        String skillName = request.getSkillName().trim();

        if (technicianSkillRepository
                .existsByTechnician_IdAndSkillNameIgnoreCase(
                        technicianId, skillName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already exists for technician");
        }

        TechnicianSkill skill = new TechnicianSkill(
                technician,
                skillName,
                request.getExpertiseLevel(),
                request.getYearsExperience()
        );

        return mapToResponse(technicianSkillRepository.save(skill));
    }

    @Transactional(readOnly = true)
    public List<TechnicianSkillResponse> getSkills(
            UUID providerId,
            UUID technicianId) {

        getTechnician(providerId, technicianId);

        return technicianSkillRepository
                .findAllByTechnician_Id(technicianId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public TechnicianSkillResponse updateSkill(
            UUID providerId,
            UUID technicianId,
            UUID skillId,
            TechnicianSkillRequest request) {

        getTechnician(providerId, technicianId);

        TechnicianSkill skill = technicianSkillRepository
                .findByIdAndTechnician_Id(skillId, technicianId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        String skillName = request.getSkillName().trim();

        boolean duplicateExists = technicianSkillRepository
                .existsByTechnician_IdAndSkillNameIgnoreCase(
                        technicianId, skillName);

        if (duplicateExists && !skill.getSkillName().equalsIgnoreCase(skillName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already exists for technician");
        }

        skill.setSkillName(skillName);
        skill.setExpertiseLevel(request.getExpertiseLevel());
        skill.setYearsExperience(request.getYearsExperience());

        return mapToResponse(technicianSkillRepository.save(skill));
    }

    @Transactional
    public void deleteSkill(
            UUID providerId,
            UUID technicianId,
            UUID skillId) {

        getTechnician(providerId, technicianId);

        TechnicianSkill skill = technicianSkillRepository
                .findByIdAndTechnician_Id(skillId, technicianId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        technicianSkillRepository.delete(skill);
    }

    private Technician getTechnician(
            UUID providerId,
            UUID technicianId) {

        return technicianRepository
                .findByIdAndProvider_Id(technicianId, providerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found"));
    }

    private TechnicianSkillResponse mapToResponse(
            TechnicianSkill skill) {

        return new TechnicianSkillResponse(
                skill.getId(),
                skill.getTechnician().getId(),
                skill.getSkillName(),
                skill.getExpertiseLevel(),
                skill.getYearsExperience(),
                skill.getCreatedAt(),
                skill.getUpdatedAt()
        );
    }
}