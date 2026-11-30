package com.fixforward.provider.security;

import com.fixforward.provider.domain.entity.Provider;
import com.fixforward.provider.repository.ProviderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("providerAuthorization")
public class ProviderAuthorizationService {
    private final ProviderRepository providerRepository;

    public ProviderAuthorizationService(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
    }

    public boolean isOwner(UUID providerId) {
        Authentication authentication = currentAuthentication();
        if (hasAuthority(authentication, "ROLE_ADMIN")) return true;
        if (!hasAuthority(authentication, "ROLE_PROVIDER")) return false;
        Provider provider = providerRepository.findById(providerId).orElse(null);
        if (provider == null) return false;
        String subject = authentication.getName();
        return subject != null && provider.getEmail() != null
                && subject.equalsIgnoreCase(provider.getEmail());
    }
    public boolean canRegisterProvider(String email) {
        Authentication authentication = currentAuthentication();
        if (hasAuthority(authentication, "ROLE_ADMIN")) return true;
        return hasAuthority(authentication, "ROLE_PROVIDER")
                && authentication.getName() != null
                && email != null
                && authentication.getName().equalsIgnoreCase(email.trim());
    }
    private Authentication currentAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
    private boolean hasAuthority(Authentication authentication, String authority) {
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }
}