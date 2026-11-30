package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.enums.ProviderVerificationStatus;
import com.fixforward.provider.dto.ProviderVerificationStatusResponse;
import com.fixforward.provider.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderVerificationServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @InjectMocks
    private ProviderVerificationService providerVerificationService;

    @Test
    void getVerificationStatusReturnsMappedResponse() {
        UUID providerId = UUID.randomUUID();
        Provider provider = createProvider();
        setProviderId(provider, providerId);
        provider.setVerificationStatus(ProviderVerificationStatus.PENDING);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));

        ProviderVerificationStatusResponse response =
                providerVerificationService.getVerificationStatus(providerId);

        assertNotNull(response);
        assertEquals(providerId, response.getProviderId());
        assertEquals(ProviderVerificationStatus.PENDING,
                response.getVerificationStatus());

        verify(providerRepository).findById(providerId);
        verifyNoMoreInteractions(providerRepository);
    }

    @Test
    void getVerificationStatusThrowsNotFoundForMissingProvider() {
        UUID providerId = UUID.randomUUID();

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> providerVerificationService.getVerificationStatus(providerId));

        assertEquals(404, exception.getStatusCode().value());
        verify(providerRepository).findById(providerId);
        verifyNoMoreInteractions(providerRepository);
    }

    @Test
    void updateVerificationStatusUpdatesAndSavesProvider() {
        UUID providerId = UUID.randomUUID();
        Provider provider = createProvider();
        setProviderId(provider, providerId);
        provider.setVerificationStatus(ProviderVerificationStatus.PENDING);

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.of(provider));
        when(providerRepository.save(provider))
                .thenReturn(provider);

        ProviderVerificationStatusResponse response =
                providerVerificationService.updateVerificationStatus(
                        providerId,
                        ProviderVerificationStatus.VERIFIED);

        assertNotNull(response);
        assertEquals(providerId, response.getProviderId());
        assertEquals(ProviderVerificationStatus.VERIFIED,
                response.getVerificationStatus());
        assertEquals(ProviderVerificationStatus.VERIFIED,
                provider.getVerificationStatus());

        verify(providerRepository).findById(providerId);
        verify(providerRepository).save(provider);
        verifyNoMoreInteractions(providerRepository);
    }

    @Test
    void updateVerificationStatusRejectsNullStatus() {
        UUID providerId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> providerVerificationService.updateVerificationStatus(
                        providerId, null));

        assertEquals("Verification status is required", exception.getMessage());
        verifyNoInteractions(providerRepository);
    }

    @Test
    void updateVerificationStatusThrowsNotFoundForMissingProvider() {
        UUID providerId = UUID.randomUUID();

        when(providerRepository.findById(providerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> providerVerificationService.updateVerificationStatus(
                        providerId, ProviderVerificationStatus.REJECTED));

        assertEquals(404, exception.getStatusCode().value());
        verify(providerRepository).findById(providerId);
        verifyNoMoreInteractions(providerRepository);
    }


    private static Provider createProvider() {
        try {
            java.lang.reflect.Constructor<Provider> constructor =
                    Provider.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(
                    "Unable to instantiate Provider test fixture", exception);
        }
    }
    private static void setProviderId(Provider provider, UUID providerId) {
        try {
            java.lang.reflect.Field field =
                    Provider.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(provider, providerId);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(
                    "Unable to set Provider ID for test fixture", exception);
        }
    }
}