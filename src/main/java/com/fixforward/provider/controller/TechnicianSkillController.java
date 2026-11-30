
package com.fixforward.provider.controller;

import com.fixforward.provider.dto.TechnicianSkillRequest;
import com.fixforward.provider.dto.TechnicianSkillResponse;
import com.fixforward.provider.service.TechnicianSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

@PreAuthorize("@providerAuthorization.isOwner(#p0)")
@RestController
@RequestMapping("/api/providers/{providerId}/technicians/{technicianId}/skills")
public class TechnicianSkillController {

    private final TechnicianSkillService technicianSkillService;

    public TechnicianSkillController(
            TechnicianSkillService technicianSkillService) {
        this.technicianSkillService = technicianSkillService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TechnicianSkillResponse addSkill(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @Valid @RequestBody TechnicianSkillRequest request) {

        return technicianSkillService.addSkill(
                providerId, technicianId, request);
    }

    @GetMapping
    public List<TechnicianSkillResponse> getSkills(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId) {

        return technicianSkillService.getSkills(
                providerId, technicianId);
    }

    @PutMapping("/{skillId}")
    public TechnicianSkillResponse updateSkill(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @PathVariable UUID skillId,
            @Valid @RequestBody TechnicianSkillRequest request) {

        return technicianSkillService.updateSkill(
                providerId, technicianId, skillId, request);
    }

    @DeleteMapping("/{skillId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSkill(
            @PathVariable UUID providerId,
            @PathVariable UUID technicianId,
            @PathVariable UUID skillId) {

        technicianSkillService.deleteSkill(
                providerId, technicianId, skillId);
    }
}
