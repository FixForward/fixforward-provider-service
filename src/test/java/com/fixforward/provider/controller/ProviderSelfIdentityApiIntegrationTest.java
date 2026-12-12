package com.fixforward.provider.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

/**
 * HTTP-stack and PostgreSQL integration coverage for the provider self-identity
 * contract consumed by Quotation Service.
 */
@SpringBootTest(properties = {
        "FIXFORWARD_JWT_SECRET=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
})
@AutoConfigureMockMvc
class ProviderSelfIdentityApiIntegrationTest {

    private static final String OWNER_EMAIL = "provider-self-api@example.test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID providerId;

    @BeforeEach
    void createProviderFixture() {
        providerId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());
        jdbcTemplate.update("""
                INSERT INTO providers (
                    id, business_name, owner_name, email, phone, description,
                    address_line, city, state, postal_code, verification_status,
                    active, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', TRUE, ?, ?)
                """,
                providerId,
                "Self Identity Integration Provider",
                "Integration Owner",
                OWNER_EMAIL,
                "+919876543210",
                "Provider self-identity integration fixture",
                "10 Integration Road",
                "Hyderabad",
                "Telangana",
                "500081",
                now,
                now);
    }

    @AfterEach
    void removeProviderFixture() {
        if (providerId != null) {
            jdbcTemplate.update("DELETE FROM providers WHERE id = ?", providerId);
        }
    }

    @Test
    void providerOwnerResolvesOnlyTheirAuthoritativeProviderProfileId() throws Exception {
        mockMvc.perform(get("/api/providers/me")
                        .with(jwt()
                                .jwt(token -> token.subject(OWNER_EMAIL))
                                .authorities(new SimpleGrantedAuthority("ROLE_PROVIDER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.providerId").value(providerId.toString()))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.addressLine").doesNotExist());
    }

    @Test
    void customerRoleCannotResolveProviderSelfIdentity() throws Exception {
        mockMvc.perform(get("/api/providers/me")
                        .with(jwt()
                                .jwt(token -> token.subject(OWNER_EMAIL))
                                .authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void providerWithoutLinkedProfileReceivesNotFound() throws Exception {
        mockMvc.perform(get("/api/providers/me")
                        .with(jwt()
                                .jwt(token -> token.subject("unlinked-provider@example.test"))
                                .authorities(new SimpleGrantedAuthority("ROLE_PROVIDER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void unauthenticatedCallerReceivesUnauthorized() throws Exception {
        mockMvc.perform(get("/api/providers/me"))
                .andExpect(status().isUnauthorized());
    }
}
