package com.fixforward.provider.dto;

import com.fixforward.provider.domain.enums.ExpertiseLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TechnicianSkillRequest {

    @NotBlank
    @Size(max = 100)
    private String skillName;

    @NotNull
    private ExpertiseLevel expertiseLevel;

    @Min(0)
    private Integer yearsExperience;

    public String getSkillName() {
        return skillName;
    }

    public ExpertiseLevel getExpertiseLevel() {
        return expertiseLevel;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }
}