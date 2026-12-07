package com.fixforward.provider.controller;

import com.fixforward.provider.dto.MatchingProviderResponse;
import com.fixforward.provider.security.ServiceClientSecurityConfig;
import com.fixforward.provider.service.ProviderMatchingQueryService;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the actual ordered service-client security filter chain used by
 * /internal/v1/matching/**. Tokens are signed with a test RSA key and verified
 * through a local JWKS endpoint, rather than using a mocked JwtAuthenticationToken.
 */
@WebMvcTest(
        controllers = ProviderMatchingController.class,
        properties = {
                "fixforward.oauth2.enabled=true",
                "fixforward.oauth2.resource-server.issuer=http://identity.test",
                "fixforward.oauth2.resource-server.audience=fixforward-internal-services"
        })
@Import(ServiceClientSecurityConfig.class)
class ProviderMatchingControllerSecurityTest {

    private static final String ISSUER = "http://identity.test";
    private static final String AUDIENCE = "fixforward-internal-services";
    private static final Instant AVAILABLE_AT = Instant.parse("2026-12-07T10:00:00Z");
    private static final UUID CATEGORY_ID =
            UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID PROVIDER_ID =
            UUID.fromString("223e4567-e89b-12d3-a456-426614174000");
    private static final UUID TECHNICIAN_ID =
            UUID.fromString("323e4567-e89b-12d3-a456-426614174000");

    private static final RSAKey SIGNING_KEY;
    private static final HttpServer JWKS_SERVER;
    private static final String JWKS_URI;

    static {
        try {
            SIGNING_KEY = new RSAKeyGenerator(2048)
                    .keyID("provider-pr12-acceptance-test")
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

    @MockitoBean
    private ProviderMatchingQueryService matchingQueryService;

    @AfterAll
    static void stopJwksServer() {
        JWKS_SERVER.stop(0);
    }

    @Test
    void validIdentityRs256MatchingReadTokenReturnsMatchingProviders() throws Exception {
        MatchingProviderResponse candidate = new MatchingProviderResponse(
                PROVIDER_ID,
                "Verified Plumbing Services",
                true,
                "VERIFIED",
                List.of(CATEGORY_ID),
                List.of(new MatchingProviderResponse.ServiceArea(
                        "Hyderabad", "Telangana", "500081", true)),
                List.of(new MatchingProviderResponse.Technician(
                        TECHNICIAN_ID,
                        true,
                        List.of(new MatchingProviderResponse.Skill("plumbing", "EXPERT", 5)),
                        true,
                        AVAILABLE_AT,
                        "Asia/Kolkata")),
                null);

        when(matchingQueryService.findCandidates(
                eq(CATEGORY_ID), eq("Hyderabad"), eq("Telangana"),
                isNull(), eq(AVAILABLE_AT)))
                .thenReturn(List.of(candidate));

        mockMvc.perform(get("/internal/v1/matching/providers")
                        .param("productCategoryId", CATEGORY_ID.toString())
                        .param("city", "Hyderabad")
                        .param("state", "Telangana")
                        .param("availableAt", AVAILABLE_AT.toString())
                        .header("Authorization", "Bearer " + serviceToken(
                                "matching.read", AUDIENCE, ISSUER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].providerId").value(PROVIDER_ID.toString()))
                .andExpect(jsonPath("$[0].providerName").value("Verified Plumbing Services"))
                .andExpect(jsonPath("$[0].technicians[0].technicianId")
                        .value(TECHNICIAN_ID.toString()));

        verify(matchingQueryService).findCandidates(
                CATEGORY_ID, "Hyderabad", "Telangana", null, AVAILABLE_AT);
    }

    @Test
    void validIdentityTokenWithoutMatchingReadScopeIsForbidden() throws Exception {
        mockMvc.perform(get("/internal/v1/matching/providers")
                        .param("productCategoryId", CATEGORY_ID.toString())
                        .param("city", "Hyderabad")
                        .param("state", "Telangana")
                        .param("availableAt", AVAILABLE_AT.toString())
                        .header("Authorization", "Bearer " + serviceToken(
                                "provider.read", AUDIENCE, ISSUER)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(matchingQueryService);
    }

    @Test
    void identityTokenWithWrongAudienceIsUnauthorized() throws Exception {
        mockMvc.perform(get("/internal/v1/matching/providers")
                        .param("productCategoryId", CATEGORY_ID.toString())
                        .param("city", "Hyderabad")
                        .param("state", "Telangana")
                        .param("availableAt", AVAILABLE_AT.toString())
                        .header("Authorization", "Bearer " + serviceToken(
                                "matching.read", "another-service", ISSUER)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(matchingQueryService);
    }

    @Test
    void requestWithoutBearerTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/internal/v1/matching/providers")
                        .param("productCategoryId", CATEGORY_ID.toString())
                        .param("city", "Hyderabad")
                        .param("state", "Telangana")
                        .param("availableAt", AVAILABLE_AT.toString()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(matchingQueryService);
    }

    private String serviceToken(String scope, String audience, String issuer)
            throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("matching-service")
                .issuer(issuer)
                .audience(audience)
                .issueTime(Date.from(now.minusSeconds(5)))
                .expirationTime(Date.from(now.plusSeconds(300)))
                .claim("scope", scope)
                .build();

        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .keyID(SIGNING_KEY.getKeyID())
                        .build(),
                claims);
        jwt.sign(new RSASSASigner(SIGNING_KEY.toPrivateKey()));
        return jwt.serialize();
    }
}
