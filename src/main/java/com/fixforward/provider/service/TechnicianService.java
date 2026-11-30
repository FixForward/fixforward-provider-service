package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.dto.TechnicianCreateRequest;
import com.fixforward.provider.dto.TechnicianResponse;
import com.fixforward.provider.dto.TechnicianUpdateRequest;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.TechnicianRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class TechnicianService {

    private final ProviderRepository providerRepository;
    private final TechnicianRepository technicianRepository;

    public TechnicianService(
            ProviderRepository providerRepository,
            TechnicianRepository technicianRepository) {
        this.providerRepository = providerRepository;
        this.technicianRepository = technicianRepository;
    }

    @Transactional
    public TechnicianResponse createTechnician(
            UUID providerId,
            TechnicianCreateRequest request) {

        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));

        Technician technician = new Technician(
        provider,
        request.getFirstName(),
        request.getLastName(),
        request.getEmail(),
        request.getPhone()
);

        Technician savedTechnician = technicianRepository.save(technician);

        return mapToResponse(savedTechnician);
    }

    @Transactional(readOnly = true)
    public List<TechnicianResponse> getTechniciansByProvider(UUID providerId) {

        if (!providerRepository.existsById(providerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found");
        }

        return technicianRepository.findAllByProvider_Id(providerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TechnicianResponse getTechnician(UUID providerId, UUID technicianId) {

        Technician technician = technicianRepository
                .findByIdAndProvider_Id(technicianId, providerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found"));

        return mapToResponse(technician);
    }

    @Transactional
    public TechnicianResponse updateTechnician(
            UUID providerId,
            UUID technicianId,
            TechnicianUpdateRequest request) {

        Technician technician = technicianRepository
                .findByIdAndProvider_Id(technicianId, providerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found"));

        technician.setFirstName(request.getFirstName());
        technician.setLastName(request.getLastName());
        technician.setEmail(request.getEmail());
        technician.setPhone(request.getPhone());

        Technician updatedTechnician = technicianRepository.save(technician);

        return mapToResponse(updatedTechnician);
    }

    @Transactional
    public TechnicianResponse updateTechnicianStatus(
            UUID providerId,
            UUID technicianId,
            boolean active) {

        Technician technician = technicianRepository
                .findByIdAndProvider_Id(technicianId, providerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found"));

        technician.setActive(active);

        Technician updatedTechnician = technicianRepository.save(technician);

        return mapToResponse(updatedTechnician);
    }

    private TechnicianResponse mapToResponse(Technician technician) {

        return new TechnicianResponse(
                technician.getId(),
                technician.getProvider().getId(),
                technician.getFirstName(),
                technician.getLastName(),
                technician.getEmail(),
                technician.getPhone(),
                technician.isActive(),
                technician.getCreatedAt(),
                technician.getUpdatedAt()
        );
    }
}
	