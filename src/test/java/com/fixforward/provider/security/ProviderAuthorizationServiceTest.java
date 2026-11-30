package com.fixforward.provider.security;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.repository.ProviderRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProviderAuthorizationServiceTest {
    private final ProviderRepository repository = mock(ProviderRepository.class);
    private final ProviderAuthorizationService authorization =
            new ProviderAuthorizationService(repository);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void providerOwnerCanAccessOwnProvider() {
        UUID providerId = UUID.randomUUID();
        Provider provider = provider("owner@example.com");
        when(repository.findById(providerId)).thenReturn(Optional.of(provider));
        authenticate("owner@example.com", "ROLE_PROVIDER");
        assertTrue(authorization.isOwner(providerId));
    }


    @Test
    void providerCannotAccessAnotherProvider() {
        UUID providerId = UUID.randomUUID();
        Provider provider = provider("other@example.com");
        when(repository.findById(providerId)).thenReturn(Optional.of(provider));
        authenticate("owner@example.com", "ROLE_PROVIDER");
        assertFalse(authorization.isOwner(providerId));
    }


    @Test
    void adminCanAccessAnyProvider() {
        authenticate("admin@example.com", "ROLE_ADMIN");
        assertTrue(authorization.isOwner(UUID.randomUUID()));
    }


    @Test
    void providerRegistrationMustMatchAuthenticatedEmail() {
        authenticate("owner@example.com", "ROLE_PROVIDER");
        assertTrue(authorization.canRegisterProvider("OWNER@example.com"));
        assertFalse(authorization.canRegisterProvider("someone@example.com"));
    }


    private Provider provider(String email) {
        Provider provider = new Provider("Business", "Owner", email, "1234567890",
                null, "Address", "City", "State", "00000");
        return provider;
    }

    private void authenticate(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, "n/a",
                        List.of(new SimpleGrantedAuthority(role))));
    }
}