package com.fixforward.provider.service;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.domain.entity.ProviderSupportedProductCategory;
import com.fixforward.provider.repository.ProviderRepository;
import com.fixforward.provider.repository.ProviderSupportedProductCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderSupportedProductCategoryServiceTest {
    @Mock ProviderRepository providerRepository;
    @Mock ProviderSupportedProductCategoryRepository categoryRepository;
    @InjectMocks ProviderSupportedProductCategoryService service;

    @Test
    void addsCategoryForExistingProvider() {
        UUID providerId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        Provider provider = mock(Provider.class);
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(categoryRepository.existsByProvider_IdAndProductCategoryId(
                providerId, categoryId)).thenReturn(false);

        assertEquals(categoryId, service.addSupportedCategory(providerId, categoryId));
        verify(categoryRepository).saveAndFlush(any(ProviderSupportedProductCategory.class));
    }

    @Test
    void rejectsDuplicateCategory() {
        UUID providerId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(mock(Provider.class)));
        when(categoryRepository.existsByProvider_IdAndProductCategoryId(
                providerId, categoryId)).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> service.addSupportedCategory(providerId, categoryId));
        verify(categoryRepository, never()).saveAndFlush(any());
    }
}
