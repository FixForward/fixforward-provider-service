package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import com.fixforward.provider.dto.ProviderProfileResponse;
import com.fixforward.provider.dto.ProviderProfileUpdateRequest;
import com.fixforward.provider.dto.ProviderRegistrationRequest;
import com.fixforward.provider.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderRegistrationServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private ProviderRegistrationService service;

    @Test
    void registerProviderCreatesProviderAndSavesIt() {
        ProviderRegistrationRequest request = registrationRequest();

        Provider savedProvider = new Provider(
                "FixForward Plumbing",
                "Test Owner",
                "owner@example.com",
                "+919876543210",
                "Plumbing services",
                "10 Main Street",
                "Hyderabad",
                "Telangana",
                "500001"
        );

        when(providerRepository.save(any(Provider.class)))
                .thenReturn(savedProvider);

        Provider result = service.registerProvider(request);

        assertNotNull(result);
        assertEquals("FixForward Plumbing", result.getBusinessName());
        assertEquals("Test Owner", result.getOwnerName());
        assertEquals("owner@example.com", result.getEmail());
        assertEquals("+919876543210", result.getPhone());
        assertEquals("Plumbing services", result.getDescription());
        assertEquals("10 Main Street", result.getAddressLine());
        assertEquals("Hyderabad", result.getCity());
        assertEquals("Telangana", result.getState());
        assertEquals("500001", result.getPostalCode());

        verify(providerRepository, times(1)).save(any(Provider.class));
    }

    @Test
    void getProviderProfileMapsProviderToResponse() {
        UUID providerId = UUID.randomUUID();

        Provider provider = new Provider(
                "FixForward Plumbing",
                "Test Owner",
                "owner@example.com",
                "+919876543210",
                "Plumbing services",
                "10 Main Street",
                "Hyderabad",
                "Telangana",
                "500001"
        );

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        ProviderProfileResponse response =
                service.getProviderProfile(providerId);

        assertNotNull(response);
        assertEquals("FixForward Plumbing", response.getBusinessName());
        assertEquals("Test Owner", response.getOwnerName());
        assertEquals("owner@example.com", response.getEmail());
        assertEquals("+919876543210", response.getPhone());
        assertEquals("Plumbing services", response.getDescription());
        assertEquals("10 Main Street", response.getAddressLine());
        assertEquals("Hyderabad", response.getCity());
        assertEquals("Telangana", response.getState());
        assertEquals("500001", response.getPostalCode());
        assertEquals(ProviderVerificationStatus.PENDING,
                response.getVerificationStatus());
        assertTrue(response.isActive());

        verify(providerRepository).findById(providerId);
    }

    @Test
    void getProviderProfileThrowsNotFoundWhenProviderMissing() {
        UUID providerId = UUID.randomUUID();

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getProviderProfile(providerId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(providerRepository).findById(providerId);
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProviderProfileUpdatesFieldsAndSaves() throws Exception {
        UUID providerId = UUID.randomUUID();

        Provider existingProvider = new Provider(
                "Old Business",
                "Old Owner",
                "old@example.com",
                "+919876543210",
                "Old description",
                "Old Address",
                "Hyderabad",
                "Telangana",
                "500001"
        );

        ProviderProfileUpdateRequest request = updateRequest();

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(existingProvider));

        when(providerRepository.save(existingProvider))
                .thenReturn(existingProvider);

        ProviderProfileResponse response =
                service.updateProviderProfile(providerId, request);

        assertNotNull(response);
        assertEquals("Updated Business", response.getBusinessName());
        assertEquals("Updated Owner", response.getOwnerName());
        assertEquals("updated@example.com", response.getEmail());
        assertEquals("+919123456789", response.getPhone());
        assertEquals("Updated description", response.getDescription());
        assertEquals("20 Updated Street", response.getAddressLine());
        assertEquals("Secunderabad", response.getCity());
        assertEquals("Telangana", response.getState());
        assertEquals("500002", response.getPostalCode());

        verify(providerRepository).findById(providerId);
        verify(providerRepository).save(existingProvider);
    }

    @Test
    void updateProviderProfileThrowsNotFoundWhenProviderMissing() throws Exception {
        UUID providerId = UUID.randomUUID();

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ProviderProfileUpdateRequest request = updateRequest();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateProviderProfile(providerId, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(providerRepository).findById(providerId);
        verify(providerRepository, never()).save(any());
    }

    @Test
    void getProviderProfileByEmailReturnsTheAuthoritativeProviderProfileId() throws Exception {
        UUID providerId = UUID.randomUUID();
        Provider provider = new Provider(
                "FixForward Plumbing", "Test Owner", "owner@example.com", "+919876543210",
                "Plumbing services", "10 Main Street", "Hyderabad", "Telangana", "500001");
        setField(provider, "id", providerId);
        when(providerRepository.findByEmailIgnoreCase("owner@example.com"))
                .thenReturn(Optional.of(provider));

        ProviderProfileResponse response = service.getProviderProfileByEmail("owner@example.com");

        assertEquals(providerId, response.getId());
        assertEquals("owner@example.com", response.getEmail());
        verify(providerRepository).findByEmailIgnoreCase("owner@example.com");
    }

    @Test
    void getProviderProfileByEmailRejectsMissingOrUnlinkedIdentity() {
        ResponseStatusException missingEmail = assertThrows(ResponseStatusException.class,
                () -> service.getProviderProfileByEmail(" "));
        assertEquals(HttpStatus.UNAUTHORIZED, missingEmail.getStatusCode());

        when(providerRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());
        ResponseStatusException notFound = assertThrows(ResponseStatusException.class,
                () -> service.getProviderProfileByEmail("unknown@example.com"));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    private ProviderRegistrationRequest registrationRequest() {
        ProviderRegistrationRequest request =
                new ProviderRegistrationRequest();

        request.setBusinessName("FixForward Plumbing");
        request.setOwnerName("Test Owner");
        request.setEmail("owner@example.com");
        request.setPhone("+919876543210");
        request.setDescription("Plumbing services");
        request.setAddressLine("10 Main Street");
        request.setCity("Hyderabad");
        request.setState("Telangana");
        request.setPostalCode("500001");

        return request;
    }

    private ProviderProfileUpdateRequest updateRequest() throws Exception {
        ProviderProfileUpdateRequest request =
                new ProviderProfileUpdateRequest();

        setField(request, "businessName", "Updated Business");
        setField(request, "ownerName", "Updated Owner");
        setField(request, "email", "updated@example.com");
        setField(request, "phone", "+919123456789");
        setField(request, "description", "Updated description");
        setField(request, "addressLine", "20 Updated Street");
        setField(request, "city", "Secunderabad");
        setField(request, "state", "Telangana");
        setField(request, "postalCode", "500002");

        return request;
    }

    private void setField(Object target, String fieldName, Object value)
            throws Exception {

        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
