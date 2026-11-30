package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import com.fixforward.provider.dto.ProviderProfileResponse;
import com.fixforward.provider.repository.ProviderRepository;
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
class ProviderRetrievalServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private ProviderRetrievalService providerRetrievalService;

    private UUID providerId;
    private Provider provider;

    @BeforeEach
    void setUp() {
        providerId = UUID.randomUUID();
        provider = createProvider(providerId);
    }

    @Test
    void getProviderByIdReturnsMappedResponse() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        ProviderProfileResponse response =
                providerRetrievalService.getProviderById(providerId);

        assertNotNull(response);
        assertEquals(providerId, response.getId());
        assertEquals("Test Business", response.getBusinessName());
        assertEquals("Test Owner", response.getOwnerName());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("9876543210", response.getPhone());
        assertEquals("Test description", response.getDescription());
        assertEquals("Test Address", response.getAddressLine());
        assertEquals("Hyderabad", response.getCity());
        assertEquals("Telangana", response.getState());
        assertEquals("500001", response.getPostalCode());
        assertEquals(ProviderVerificationStatus.PENDING,
                response.getVerificationStatus());
        assertTrue(response.isActive());

        verify(providerRepository).findById(providerId);
    }

    @Test
    void getProviderByIdThrowsNotFoundWhenProviderMissing() {
        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        var exception = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> providerRetrievalService.getProviderById(providerId)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Provider not found", exception.getReason());
    }

    @Test
    void getAllProvidersReturnsMappedResponses() {
        UUID secondId = UUID.randomUUID();
        Provider secondProvider = createProvider(secondId);

        when(providerRepository.findAll())
                .thenReturn(List.of(provider, secondProvider));

        List<ProviderProfileResponse> responses =
                providerRetrievalService.getAllProviders();

        assertEquals(2, responses.size());
        assertEquals(providerId, responses.get(0).getId());
        assertEquals(secondId, responses.get(1).getId());
        assertEquals("Test Business", responses.get(0).getBusinessName());

        verify(providerRepository).findAll();
    }

    @Test
    void getAllProvidersReturnsEmptyListWhenNoProvidersExist() {
        when(providerRepository.findAll())
                .thenReturn(List.of());

        List<ProviderProfileResponse> responses =
                providerRetrievalService.getAllProviders();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(providerRepository).findAll();
    }

    private Provider createProvider(UUID id) {
        try {
            Constructor<Provider> constructor =
                    Provider.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            Provider result = constructor.newInstance();

            setField(result, "id", id);
            setField(result, "businessName", "Test Business");
            setField(result, "ownerName", "Test Owner");
            setField(result, "email", "test@example.com");
            setField(result, "phone", "9876543210");
            setField(result, "description", "Test description");
            setField(result, "addressLine", "Test Address");
            setField(result, "city", "Hyderabad");
            setField(result, "state", "Telangana");
            setField(result, "postalCode", "500001");
            setField(result, "verificationStatus",
                    ProviderVerificationStatus.PENDING);
            setField(result, "active", true);

            Instant now = Instant.now();
            setField(result, "createdAt", now);
            setField(result, "updatedAt", now);

            return result;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to construct Provider test fixture", e);
        }
    }

    private void setField(Object target, String fieldName, Object value)
            throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}