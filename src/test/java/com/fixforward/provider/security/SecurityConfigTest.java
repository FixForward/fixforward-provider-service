package com.fixforward.provider.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {
    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void acceptsProviderRoleFromIdentityRs256UserToken() {
        Jwt jwt = Jwt.withTokenValue("provider-token")
                .header("alg", "RS256")
                .claim("roles", List.of("ROLE_PROVIDER"))
                .claim("userId", "provider-user-id")
                .build();

        assertThat(securityConfig.extractAuthorities(jwt)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_PROVIDER");
    }

    @Test
    void acceptsInternalScopesWithoutTrustingRolesOnMachineToken() {
        Jwt jwt = Jwt.withTokenValue("machine-token")
                .header("alg", "RS256")
                .claim("client_id", "fixforward-matching-service")
                .claim("scope", "matching.read")
                .claim("roles", List.of("ROLE_PROVIDER"))
                .build();

        assertThat(securityConfig.extractAuthorities(jwt)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("SCOPE_matching.read");
    }

    @Test
    void acceptsLegacyHs256ProviderRoleToken() {
        Jwt jwt = Jwt.withTokenValue("legacy-provider-token")
                .header("alg", "HS256")
                .claim("roles", List.of("ROLE_PROVIDER"))
                .build();

        assertThat(securityConfig.extractAuthorities(jwt)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_PROVIDER");
    }
}
