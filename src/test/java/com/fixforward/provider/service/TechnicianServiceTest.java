package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.Technician;
import com.fixforward.provider.dto.TechnicianCreateRequest;
import com.fixforward.provider.dto.TechnicianUpdateRequest;
import com.fixforward.provider.dto.TechnicianResponse;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.TechnicianRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TechnicianServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private TechnicianRepository technicianRepository;

    @InjectMocks
    private TechnicianService technicianService;

    private UUID providerId;
    private UUID technicianId;
    private Provider provider;
    private Technician technician;
    private Instant createdAt;
    private Instant updatedAt;

    @BeforeEach
    void setUp() throws Exception {
        providerId = UUID.randomUUID();
        technicianId = UUID.randomUUID();

        createdAt = Instant.parse("2026-01-01T10:00:00Z");
        updatedAt = Instant.parse("2026-01-02T10:00:00Z");

        provider = createProvider();
        technician = createTechnician(provider);

        setField(provider, "id", providerId);
        setField(technician, "id", technicianId);
        setField(technician, "createdAt", createdAt);
        setField(technician, "updatedAt", updatedAt);
    }

    @Test
    void createTechnicianCreatesAndMapsResponse() throws Exception {
        TechnicianCreateRequest request = createRequest(
                TechnicianCreateRequest.class,
                "firstName", "John",
                "lastName", "Smith",
                "email", "john.smith@example.com",
                "phone", "+12345678901"
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(technicianRepository.save(any(Technician.class))).thenAnswer(invocation -> {
            Technician saved = invocation.getArgument(0);
            setField(saved, "id", technicianId);
            setField(saved, "createdAt", createdAt);
            setField(saved, "updatedAt", updatedAt);
            return saved;
        });

        TechnicianResponse response =
                technicianService.createTechnician(providerId, request);

        assertNotNull(response);
        assertEquals(technicianId, response.getId());
        assertEquals(providerId, response.getProviderId());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals("john.smith@example.com", response.getEmail());
        assertEquals("+12345678901", response.getPhone());
        assertTrue(response.isActive());

        verify(providerRepository).findById(providerId);
        verify(technicianRepository).save(any(Technician.class));
    }

    @Test
    void createTechnicianThrowsNotFoundForMissingProvider() throws Exception {
        TechnicianCreateRequest request = createRequest(
                TechnicianCreateRequest.class,
                "firstName", "John",
                "lastName", "Smith",
                "email", "john.smith@example.com",
                "phone", "+12345678901"
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.empty());

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> technicianService.createTechnician(providerId, request)
        );

        verify(technicianRepository, never()).save(any());
    }

    @Test
    void getTechniciansByProviderReturnsMappedList() {
        when(providerRepository.existsById(providerId)).thenReturn(true);
        when(technicianRepository.findAllByProvider_Id(providerId))
                .thenReturn(List.of(technician));

        List<TechnicianResponse> responses =
                technicianService.getTechniciansByProvider(providerId);

        assertEquals(1, responses.size());
        assertEquals(technicianId, responses.get(0).getId());
        assertEquals(providerId, responses.get(0).getProviderId());
        assertEquals("John", responses.get(0).getFirstName());
        assertEquals("Smith", responses.get(0).getLastName());

        verify(technicianRepository).findAllByProvider_Id(providerId);
    }

    @Test
    void getTechniciansByProviderThrowsNotFoundForMissingProvider() {
        when(providerRepository.existsById(providerId)).thenReturn(false);

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> technicianService.getTechniciansByProvider(providerId)
        );

        verify(technicianRepository, never()).findAllByProvider_Id(any());
    }

    @Test
    void getTechnicianReturnsMappedResponse() {
        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.of(technician));

        TechnicianResponse response =
                technicianService.getTechnician(providerId, technicianId);

        assertNotNull(response);
        assertEquals(technicianId, response.getId());
        assertEquals(providerId, response.getProviderId());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals("john.smith@example.com", response.getEmail());
        assertEquals("+12345678901", response.getPhone());
        assertTrue(response.isActive());
    }

    @Test
    void getTechnicianThrowsNotFoundForMissingTechnician() {
        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.empty());

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> technicianService.getTechnician(providerId, technicianId)
        );
    }

    @Test
    void updateTechnicianUpdatesFieldsAndSaves() throws Exception {
        TechnicianUpdateRequest request = createRequest(
                TechnicianUpdateRequest.class,
                "firstName", "Jane",
                "lastName", "Doe",
                "email", "jane.doe@example.com",
                "phone", "+12345678902"
        );

        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.of(technician));
        when(technicianRepository.save(any(Technician.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianResponse response =
                technicianService.updateTechnician(providerId, technicianId, request);

        assertEquals("Jane", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("jane.doe@example.com", response.getEmail());
        assertEquals("+12345678902", response.getPhone());

        verify(technicianRepository).save(technician);
    }

    @Test
    void updateTechnicianThrowsNotFoundForMissingTechnician() throws Exception {
        TechnicianUpdateRequest request = createRequest(
                TechnicianUpdateRequest.class,
                "firstName", "Jane",
                "lastName", "Doe",
                "email", "jane.doe@example.com",
                "phone", "+12345678902"
        );

        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.empty());

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> technicianService.updateTechnician(providerId, technicianId, request)
        );

        verify(technicianRepository, never()).save(any());
    }

    @Test
    void updateTechnicianStatusUpdatesAndSaves() {
        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.of(technician));
        when(technicianRepository.save(any(Technician.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TechnicianResponse response =
                technicianService.updateTechnicianStatus(providerId, technicianId, false);

        assertFalse(response.isActive());
        assertFalse(technician.isActive());
        verify(technicianRepository).save(technician);
    }

    @Test
    void updateTechnicianStatusThrowsNotFoundForMissingTechnician() {
        when(technicianRepository.findByIdAndProvider_Id(technicianId, providerId))
                .thenReturn(Optional.empty());

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> technicianService.updateTechnicianStatus(
                        providerId, technicianId, false
                )
        );

        verify(technicianRepository, never()).save(any());
    }

    private Provider createProvider() throws Exception {
        Provider instance = new Provider(
                "Test Business",
                "Test Owner",
                "owner@example.com",
                "+12345678901",
                "Test description",
                "123 Main Street",
                "Test City",
                "Test State",
                "12345"
        );
        return instance;
    }

    private Technician createTechnician(Provider provider) {
        return new Technician(
                provider,
                "John",
                "Smith",
                "john.smith@example.com",
                "+12345678901"
        );
    }

    private static void setField(Object target, String fieldName, Object value)
            throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static <T> T createRequest(
            Class<T> requestClass,
            Object... fieldValuePairs) throws Exception {

        Constructor<T> constructor = requestClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        T instance = constructor.newInstance();

        for (int i = 0; i < fieldValuePairs.length; i += 2) {
            setField(instance, (String) fieldValuePairs[i], fieldValuePairs[i + 1]);
        }

        return instance;
    }
}