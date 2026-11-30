package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.ProviderServiceArea;
import com.fixforward.provider.dto.ProviderServiceAreaRequest;
import com.fixforward.provider.dto.ProviderServiceAreaResponse;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.ProviderServiceAreaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceAreaServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private ProviderServiceAreaRepository providerServiceAreaRepository;

    @InjectMocks
    private ProviderServiceAreaService service;

    private UUID providerId;
    private UUID areaId;
    private Provider provider;
    private ProviderServiceArea area;

    @BeforeEach
    void setUp() throws Exception {
        providerId = UUID.randomUUID();
        areaId = UUID.randomUUID();

        provider = provider();

        setField(provider, "id", providerId);

        area = new ProviderServiceArea(
                provider,
                "Hyderabad",
                "Telangana",
                "500001"
        );

        setField(area, "id", areaId);
        setField(area, "createdAt", Instant.parse("2026-01-01T00:00:00Z"));
        setField(area, "updatedAt", Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void createServiceAreaCreatesAndMapsResponse() {
        ProviderServiceAreaRequest request =
                request(" Hyderabad ", " Telangana ", " 500001 ", null);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId, "Hyderabad", "Telangana", "500001"))
                .thenReturn(false);

        when(providerServiceAreaRepository.save(any(ProviderServiceArea.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProviderServiceAreaResponse response =
                service.createServiceArea(providerId, request);

        assertEquals(providerId, response.getProviderId());
        assertEquals("Hyderabad", response.getCity());
        assertEquals("Telangana", response.getState());
        assertEquals("500001", response.getPostalCode());
        assertTrue(response.isActive());

        verify(providerServiceAreaRepository).save(any(ProviderServiceArea.class));
    }

    @Test
    void createServiceAreaNormalizesBlankOptionalPostalCodeToNull() {
        ProviderServiceAreaRequest request =
                request("Hyderabad", "Telangana", "   ", false);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId, "Hyderabad", "Telangana", null))
                .thenReturn(false);

        when(providerServiceAreaRepository.save(any(ProviderServiceArea.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProviderServiceAreaResponse response =
                service.createServiceArea(providerId, request);

        assertNull(response.getPostalCode());
        assertFalse(response.isActive());
    }

    @Test
    void createServiceAreaRejectsDuplicate() {
        ProviderServiceAreaRequest request =
                request("Hyderabad", "Telangana", "500001", null);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId, "Hyderabad", "Telangana", "500001"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createServiceArea(providerId, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void createServiceAreaRejectsMissingProvider() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createServiceArea(
                        providerId,
                        request("Hyderabad", "Telangana", "500001", null))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void createServiceAreaRejectsBlankCity() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createServiceArea(
                        providerId,
                        request("   ", "Telangana", "500001", null))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void createServiceAreaRejectsBlankState() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createServiceArea(
                        providerId,
                        request("Hyderabad", "   ", "500001", null))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void getServiceAreasReturnsMappedAreas() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findAllByProvider_Id(providerId))
                .thenReturn(List.of(area));

        List<ProviderServiceAreaResponse> responses =
                service.getServiceAreas(providerId);

        assertEquals(1, responses.size());
        assertEquals(areaId, responses.get(0).getId());
        assertEquals(providerId, responses.get(0).getProviderId());
        assertEquals("Hyderabad", responses.get(0).getCity());
    }

    @Test
    void getServiceAreasRejectsMissingProvider() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getServiceAreas(providerId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(providerServiceAreaRepository, never())
                .findAllByProvider_Id(any());
    }

    @Test
    void updateServiceAreaUpdatesLocationAndActiveStatus() {
        ProviderServiceAreaRequest request =
                request("Secunderabad", "Telangana", "500003", false);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.of(area));

        when(providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId, "Secunderabad", "Telangana", "500003"))
                .thenReturn(false);

        when(providerServiceAreaRepository.save(any(ProviderServiceArea.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProviderServiceAreaResponse response =
                service.updateServiceArea(providerId, areaId, request);

        assertEquals("Secunderabad", response.getCity());
        assertEquals("Telangana", response.getState());
        assertEquals("500003", response.getPostalCode());
        assertFalse(response.isActive());
    }

    @Test
    void updateServiceAreaDoesNotCheckDuplicateForUnchangedLocation() {
        ProviderServiceAreaRequest request =
                request("Hyderabad", "Telangana", "500001", true);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.of(area));

        when(providerServiceAreaRepository.save(any(ProviderServiceArea.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProviderServiceAreaResponse response =
                service.updateServiceArea(providerId, areaId, request);

        assertTrue(response.isActive());

        verify(providerServiceAreaRepository, never())
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        any(), any(), any(), any());
    }

    @Test
    void updateServiceAreaRejectsDuplicateChangedLocation() {
        ProviderServiceAreaRequest request =
                request("Secunderabad", "Telangana", "500003", null);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.of(area));

        when(providerServiceAreaRepository
                .existsByProvider_IdAndCityIgnoreCaseAndStateIgnoreCaseAndPostalCode(
                        providerId, "Secunderabad", "Telangana", "500003"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateServiceArea(providerId, areaId, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void updateServiceAreaRejectsAreaNotOwnedByProvider() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateServiceArea(
                        providerId,
                        areaId,
                        request("Secunderabad", "Telangana", "500003", null))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).save(any());
    }

    @Test
    void deleteServiceAreaDeletesOwnedArea() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.of(area));

        service.deleteServiceArea(providerId, areaId);

        verify(providerServiceAreaRepository).delete(area);
    }

    @Test
    void deleteServiceAreaRejectsMissingArea() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        when(providerServiceAreaRepository.findByIdAndProvider_Id(areaId, providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteServiceArea(providerId, areaId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).delete(any());
    }

    @Test
    void deleteServiceAreaRejectsMissingProvider() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteServiceArea(providerId, areaId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(providerServiceAreaRepository, never()).delete(any());
    }

    private Provider provider() {
        return new Provider(
                "Test Provider",
                "Test Owner",
                "test@example.com",
                "+919876543210",
                "Description",
                "Test Address",
                "Hyderabad",
                "Telangana",
                "500001"
        );
    }

    private ProviderServiceAreaRequest request(
            String city,
            String state,
            String postalCode,
            Boolean active) {

        ProviderServiceAreaRequest request = new ProviderServiceAreaRequest();

        setFieldUnchecked(request, "city", city);
        setFieldUnchecked(request, "state", state);
        setFieldUnchecked(request, "postalCode", postalCode);
        setFieldUnchecked(request, "active", active);

        return request;
    }

    private void setFieldUnchecked(Object target, String name, Object value) {
        try {
            setField(target, name, value);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void setField(Object target, String name, Object value)
            throws Exception {

        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}