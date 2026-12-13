package com.fixforward.provider.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfSystemProperty(named = "fixforward.identity.acceptance.enabled", matches = "true")
class IdentityProviderAcceptanceTest {
    private static String env(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required Identity acceptance environment: " + key);
        }
        return value;
    }

    private static String issuer() { return env("FIXFORWARD_IDENTITY_ISSUER"); }
    private static String jwksUri() { return env("FIXFORWARD_IDENTITY_JWKS_URI"); }
    private static String audience() {
        return System.getenv().getOrDefault("FIXFORWARD_IDENTITY_AUDIENCE",
                "fixforward-internal-services");
    }

    @DynamicPropertySource
    static void configureIdentityResourceServer(DynamicPropertyRegistry registry) {
        registry.add("fixforward.oauth2.enabled", () -> true);
        registry.add("fixforward.oauth2.resource-server.jwk-set-uri", IdentityProviderAcceptanceTest::jwksUri);
        registry.add("fixforward.oauth2.resource-server.issuer", IdentityProviderAcceptanceTest::issuer);
        registry.add("fixforward.oauth2.resource-server.audience", IdentityProviderAcceptanceTest::audience);
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    void identityIssuedMatchingTokenAuthenticatesAgainstProviderWithRealDatabaseData() throws Exception {
        UUID providerId = UUID.randomUUID();
        UUID technicianId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        UUID categoryLinkId = UUID.randomUUID();
        UUID serviceAreaId = UUID.randomUUID();
        UUID skillId = UUID.randomUUID();
        UUID weeklyAvailabilityId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());

        insertFixture(providerId, technicianId, categoryId, categoryLinkId,
                serviceAreaId, skillId, weeklyAvailabilityId, now);

        try {
            String token = requestIdentityToken();
            Instant requestedStart = LocalDate.now(ZoneOffset.UTC)
                    .with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
                    .plusWeeks(1).atTime(10, 0).toInstant(ZoneOffset.UTC);
            Instant requestedEnd = requestedStart.plusSeconds(1800);
            mockMvc.perform(get("/internal/v1/matching/providers")
                            .param("productCategoryId", categoryId.toString())
                            .param("city", "Hyderabad")
                            .param("state", "Telangana")
                            .param("postalCode", "500081")
                            .param("requestedAppointmentStart", requestedStart.toString())
                            .param("requestedAppointmentEnd", requestedEnd.toString())
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].providerId").value(providerId.toString()))
                    .andExpect(jsonPath("$[0].providerName").value("Identity Acceptance Provider"))
                    .andExpect(jsonPath("$[0].verificationStatus").value("VERIFIED"))
                    .andExpect(jsonPath("$[0].technicians[0].technicianId")
                            .value(technicianId.toString()))
                    .andExpect(jsonPath("$[0].technicians[0].available").value(true))
                    .andExpect(jsonPath("$[0].technicians[0].skills[0].name")
                            .value("plumbing"));
        } finally {
            deleteFixture(providerId, technicianId, categoryLinkId, serviceAreaId,
                    skillId, weeklyAvailabilityId);
        }
    }

    private String requestIdentityToken() throws Exception {
        String identityBaseUrl = env("FIXFORWARD_IDENTITY_BASE_URL");
        String clientId = env("FIXFORWARD_IDENTITY_CLIENT_ID");
        String clientSecret = env("FIXFORWARD_IDENTITY_CLIENT_SECRET");
        String basic = Base64.getEncoder().encodeToString(
                (clientId + ":" + clientSecret)
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(identityBaseUrl + "/oauth2/token"))
                .header("Authorization", "Basic " + basic)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "grant_type=client_credentials&scope=matching.read"))
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode())
                .withFailMessage("Identity token endpoint returned %s: %s",
                        response.statusCode(), response.body())
                .isEqualTo(200);
        String responseBody = response.body();
        String tokenType = jsonString(responseBody, "token_type");
        String scope = jsonString(responseBody, "scope");
        String token = jsonString(responseBody, "access_token");
        assertThat(tokenType).isEqualToIgnoringCase("Bearer");
        assertThat(scope).contains("matching.read");
        assertThat(token).isNotBlank();
        return token;
    }

    private void insertFixture(UUID providerId, UUID technicianId, UUID categoryId,
            UUID categoryLinkId, UUID serviceAreaId, UUID skillId,
            UUID weeklyAvailabilityId, Timestamp now) {
        jdbcTemplate.update("""
                INSERT INTO providers (
                    id, business_name, owner_name, email, phone, description,
                    address_line, city, state, postal_code, verification_status,
                    active, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'VERIFIED', TRUE, ?, ?)
                """, providerId, "Identity Acceptance Provider", "Acceptance Owner",
                "identity-acceptance-provider@example.test", "9000000000",
                "Acceptance fixture", "Test Address", "Hyderabad", "Telangana",
                "500081", now, now);
        jdbcTemplate.update("""
                INSERT INTO technicians (
                    id, provider_id, first_name, last_name, email, phone,
                    active, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, TRUE, ?, ?)
                """, technicianId, providerId, "Identity", "Technician",
                "identity-acceptance-technician@example.test", "9000000001", now, now);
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
                ) VALUES (?, ?, 1, TIME '15:00', TIME '17:00')
                """, weeklyAvailabilityId, technicianId);
    }

    private void deleteFixture(UUID providerId, UUID technicianId,
            UUID categoryLinkId, UUID serviceAreaId, UUID skillId,
            UUID weeklyAvailabilityId) {
        jdbcTemplate.update("DELETE FROM technician_weekly_availability WHERE id = ?",
                weeklyAvailabilityId);
        jdbcTemplate.update("DELETE FROM technician_availability_settings WHERE technician_id = ?",
                technicianId);
        jdbcTemplate.update("DELETE FROM technician_skills WHERE id = ?", skillId);
        jdbcTemplate.update("DELETE FROM provider_supported_product_categories WHERE id = ?",
                categoryLinkId);
        jdbcTemplate.update("DELETE FROM provider_service_areas WHERE id = ?", serviceAreaId);
        jdbcTemplate.update("DELETE FROM technicians WHERE id = ?", technicianId);
        jdbcTemplate.update("DELETE FROM providers WHERE id = ?", providerId);
    }

    private static String jsonString(String json, String field) {
        String expression = "\"" + Pattern.quote(field) + "\"\\s*:\\s*\"([^\"]*)\"";
        Matcher matcher = Pattern.compile(expression).matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("Identity token response is missing JSON field: " + field);
        }
        return matcher.group(1);
    }
}
