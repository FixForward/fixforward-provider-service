package com.fixforward.provider.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                this::extractAuthorities);

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/internal/v1/matching/**")
                            .hasAuthority("SCOPE_matching.read")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter)));

        return http.build();
    }

    Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        boolean internalServiceToken = "RS256".equals(jwt.getHeaders().get("alg"))\n                && (jwt.getClaims().containsKey("client_id")\n                    || jwt.getClaims().containsKey("scope") || jwt.getClaims().containsKey("scp"));

        // Identity user roles are trusted for HS256 and RS256 user tokens; machine tokens are identified by client claims.
        if (!internalServiceToken) {
            Object roles = jwt.getClaims().get("roles");
            if (roles instanceof Collection<?> roleValues) {
                roleValues.stream().filter(String.class::isInstance)
                        .map(String.class::cast)
                        .map(SimpleGrantedAuthority::new)
                        .forEach(authorities::add);
            } else if (roles instanceof String role) {
                authorities.add(new SimpleGrantedAuthority(role));
            }
        }

        // Internal scopes are trusted only on Identity-issued RS256 tokens.
        if (internalServiceToken) {
            Object scopes = jwt.getClaims().get("scope");
            if (scopes == null) {
                scopes = jwt.getClaims().get("scp");
            }
            if (scopes instanceof String scopeString) {
                for (String scope : scopeString.split("\\s+")) {
                    if (!scope.isBlank()) {
                        authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope));
                    }
                }
            } else if (scopes instanceof Collection<?> scopeValues) {
                scopeValues.stream().filter(String.class::isInstance)
                        .map(String.class::cast)
                        .map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope))
                        .forEach(authorities::add);
            }
        }
        return authorities;
    }
}
