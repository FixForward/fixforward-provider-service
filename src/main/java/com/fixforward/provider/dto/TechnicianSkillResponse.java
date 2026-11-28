package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.ExpertiseLevel;

import java.time.Instant;
import java.util.UUID;

public class TechnicianSkillResponse {

    private UUID id;
    private UUID technicianId;
    private String skillName;
    private ExpertiseLevel expertiseLevel;
    private Integer yearsExperience;
    private Instant createdAt;
    private Instant updatedAt;

    public TechnicianSkillResponse(
            UUID id,
            UUID technicianId,
            String skillName,
            ExpertiseLevel expertiseLevel,
            Integer yearsExperience,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.technicianId = technicianId;
        this.skillName = skillName;
        this.expertiseLevel = expertiseLevel;
        this.yearsExperience = yearsExperience;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTechnicianId() {
        return technicianId;
    }

    public String getSkillName() {
        return skillName;
    }

    public ExpertiseLevel getExpertiseLevel() {
        return expertiseLevel;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}