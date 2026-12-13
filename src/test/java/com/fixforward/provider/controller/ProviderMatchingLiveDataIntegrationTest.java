package com.fixforward.provider.controller;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Date;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Database-backed acceptance coverage for the Provider matching read API.
 * It uses the real ProviderMatchingQueryService, PostgreSQL repositories,
 * RS256 token validation and the Identity JWKS contract.
 */
@SpringBootTest(properties = {
        "FIXFORWARD_JWT_SECRET=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "fixforward.oauth2.enabled=true",
        "fixforward.oauth2.resource-server.issuer=http://identity.test",
        "fixforward.oauth2.resource-server.audience=fixforward-internal-services"
})
@AutoConfigureMockMvc
class ProviderMatchingLiveDataIntegrationTest {

    private static final String ISSUER = "http://identity.test";
    private static final String AUDIENCE = "fixforward-internal-services";
    private static final Instant AVAILABLE_AT = Instant.parse("2026-12-07T10:00:00Z");

    private static final RSAKey SIGNING_KEY;
    private static final HttpServer JWKS_SERVER;
    private static final String JWKS_URI;

    static {
        try {
            SIGNING_KEY = new RSAKeyGenerator(2048)
                    .keyID("provider-pr12-db-integration")
                    .generate();
            JWKS_SERVER = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            JWKS_SERVER.createContext("/oauth2/jwks", exchange -> {
                byte[] body = new JWKSet(SIGNING_KEY.toPublicJWK())
                        .toString()
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(body);
                }
            });
            JWKS_SERVER.start();
            JWKS_URI = "http://127.0.0.1:" + JWKS_SERVER.getAddress().getPort()
                    + "/oauth2/jwks";
        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    @DynamicPropertySource
    static void registerJwksEndpoint(DynamicPropertyRegistry registry) {
        registry.add("fixforward.oauth2.resource-server.jwk-set-uri", () -> JWKS_URI);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID providerId;
    private UUID technicianId;
    private UUID categoryId;
    private UUID serviceAreaId;
    private UUID skillId;
    private UUID categoryLinkId;
    private UUID weeklyAvailabilityId;

    @BeforeEach
    void insertEligibleProviderFixture() {
        providerId = UUID.randomUUID();
        technicianId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        serviceAreaId = UUID.randomUUID();
        skillId = UUID.randomUUID();
        categoryLinkId = UUID.randomUUID();
        weeklyAvailabilityId = UUID.randomUUID();

        Timestamp now = Timestamp.from(Instant.now());

        jdbcTemplate.update("""
                INSERT INTO providers (
                    id, business_name, owner_name, email, phone, description,
                    address_line, city, state, postal_code, verification_status,
                    active, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'VERIFIED', TRUE, ?, ?)
                """,
                providerId, "PR12 Verified Plumbing", "Test Owner",
                "pr12-provider@example.test", "9000000000", "Integration fixture",
                "Test Address", "Hyderabad", "Telangana", "500081", now, now);

        jdbcTemplate.update("""
                INSERT INTO technicians (
                    id, provider_id, first_name, last_name, email, phone,
                    active, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, TRUE, ?, ?)
                """,
                technicianId, providerId, "Test", "Technician",
                "pr12-technician@example.test", "9000000001", now, now);

        jdbcTemplate.update("""
                INSERT INTO provider_supported_product_categories (
                    id, provider_id, product_category_id, created_at
                ) VALUES (?, ?, ?, ?)
                """, categoryLinkId, providerId, categoryId, now);

        jdbcTemplate.update("""
                INSERT INTO provider_service_areas (
                    id, provider_id, city, state, postal_code, active, created_at, updated_at
                ) VALUES (?, ?, 'Hyderabad', 'Telangana', '500081', TRUE, ?, ?)
                """, serviceAreaId, providerId, now, now);

        jdbcTemplate.update("""
                INSERT INTO technician_skills (
                    id, technician_id, skill_name, expertise_level,
                    years_experience, created_at, updated_at
                ) VALUES (?, ?, 'plumbing', 'EXPERT', 5, ?, ?)
                """, skillId, technicianId, now, now);

        jdbcTemplate.update("""
                INSERT INTO technician_availability_settings (technician_id, timezone)
                VALUES (?, 'Asia/Kolkata')
                """, technicianId);

        jdbcTemplate.update("""
                INSERT INTO technician_weekly_availability (
                    id, technician_id, day_of_week, start_time, end_time
                ) VALUES (?, ?, 1, ?, ?)
                """,
                weeklyAvailabilityId, technicianId,
                Time.valueOf(LocalTime.of(15, 0)),
                Time.valueOf(LocalTime.of(17, 0)));
    }

    @AfterEach
    void removeEligibleProviderFixture() {
        if (technicianId == null) {
            return;
        }
        jdbcTemplate.update(
                "DELETE FROM technician_weekly_availability WHERE id = ?",
                weeklyAvailabilityId);
        jdbcTemplate.update(
                "DELETE FROM technician_availability_settings WHERE technician_id = ?",
                technicianId);
        jdbcTemplate.update("DELETE FROM technician_skills WHERE id = ?", skillId);
        jdbcTemplate.update(
                "DELETE FROM provider_supported_product_categories WHERE id = ?",
                categoryLinkId);
        jdbcTemplate.update("DELETE FROM provider_service_areas WHERE id = ?", serviceAreaId);
        jdbcTemplate.update("DELETE FROM technicians WHERE id = ?", technicianId);
        jdbcTemplate.update("DELETE FROM providers WHERE id = ?", providerId);
    }

    @AfterAll
    static void stopJwksServer() {
        JWKS_SERVER.stop(0);
    }

    @Test
    void realRs256MatchingRequestReturnsPersistedEligibleProviderData() throws Exception {
        performMatchingRequest(matchingServiceToken("scope", "matching.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].providerId").value(providerId.toString()))
                .andExpect(jsonPath("$[0].providerName").value("PR12 Verified Plumbing"))
                .andExpect(jsonPath("$[0].active").value(true))
                .andExpect(jsonPath("$[0].verificationStatus").value("VERIFIED"))
                .andExpect(jsonPath("$[0].supportedProductCategoryIds[0]")
                        .value(categoryId.toString()))
                .andExpect(jsonPath("$[0].technicians[0].technicianId")
                        .value(technicianId.toString()))
                .andExpect(jsonPath("$[0].technicians[0].available").value(true))
                .andExpect(jsonPath("$[0].technicians[0].skills[0].name")
                        .value("plumbing"));
    }

    @Test
    void technicianMustBeAvailableForTheCompleteAppointmentWindow() throws Exception {
        performMatchingRequest(matchingServiceToken("scope", "matching.read"),
                AVAILABLE_AT, AVAILABLE_AT.plusSeconds(9_000))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].technicians[0].available").value(false));
    }

    @Test
    void acceptsMatchingReadScopeFromScpClaim() throws Exception {
        performMatchingRequest(matchingServiceToken("scp", "matching.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].providerId").value(providerId.toString()));
    }

    @Test
    void rejectsRs256TokenWithoutMatchingReadScope() throws Exception {
        performMatchingRequest(matchingServiceToken(null, null))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsInvalidBearerToken() throws Exception {
        performMatchingRequest("not-a-valid-jwt")
                .andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.ResultActions performMatchingRequest(String token)
            throws Exception {
        return performMatchingRequest(token, AVAILABLE_AT, AVAILABLE_AT.plusSeconds(1800));
    }

    private org.springframework.test.web.servlet.ResultActions performMatchingRequest(
            String token, Instant requestedStart, Instant requestedEnd) throws Exception {
        return mockMvc.perform(get("/internal/v1/matching/providers")
                .param("productCategoryId", categoryId.toString())
                .param("city", "Hyderabad")
                .param("state", "Telangana")
                .param("postalCode", "500081")
                .param("requestedAppointmentStart", requestedStart.toString())
                .param("requestedAppointmentEnd", requestedEnd.toString())
                .header("Authorization", "Bearer " + token));
    }

    private String matchingServiceToken(String scopeClaim, String scopeValue) throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .subject("matching-service")
                .issuer(ISSUER)
                .audience(AUDIENCE)
                .issueTime(Date.from(now.minusSeconds(5)))
                .expirationTime(Date.from(now.plusSeconds(300)));
        if (scopeClaim != null && scopeValue != null) {
            claims.claim(scopeClaim, scopeValue);
        }

        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .keyID(SIGNING_KEY.getKeyID())
                        .build(),
                claims.build());
        jwt.sign(new RSASSASigner(SIGNING_KEY.toPrivateKey()));
        return jwt.serialize();
    }
}
