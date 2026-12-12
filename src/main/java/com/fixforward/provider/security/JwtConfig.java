package com.fixforward.provider.security;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(@Value("${fixforward.jwt.secret}") String secret) {
        byte[] decodedKey = Base64.getDecoder().decode(secret);
        if (decodedKey.length < 32) {
            throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        }
        return new SecretKeySpec(decodedKey, "HmacSHA256");
    }

    /**
     * HS256 legacy identity tokens, RS256 Identity user tokens and RS256 machine tokens
     * use separate JWK endpoints and audience/issuer validators. Unverified claims select
     * a verifier only; the selected decoder still verifies the signature and claims.
     */
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            @Value("${fixforward.oauth2.enabled:false}") boolean oauth2Enabled,
            @Value("${fixforward.jwt.jwk-set-uri:http://localhost:8080/oauth2/jwks}") String identityJwkSetUri,
            @Value("${fixforward.jwt.issuer:http://localhost:8080}") String identityIssuer,
            @Value("${fixforward.jwt.audience:fixforward-api}") String identityAudience,
            @Value("${fixforward.oauth2.resource-server.jwk-set-uri:http://localhost:8081/oauth2/jwks}") String machineJwkSetUri,
            @Value("${fixforward.oauth2.resource-server.issuer:http://localhost:8081}") String machineIssuer,
            @Value("${fixforward.oauth2.resource-server.audience:fixforward-internal-services}") String machineAudience) {
        return createDecoder(jwtSecretKey, oauth2Enabled, identityJwkSetUri, identityIssuer,
                identityAudience, machineJwkSetUri, machineIssuer, machineAudience);
    }

    JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey, boolean oauth2Enabled, String jwkSetUri,
            String issuer, String machineAudience) {
        return createDecoder(jwtSecretKey, oauth2Enabled, jwkSetUri, issuer,
                "fixforward-api", jwkSetUri, issuer, machineAudience);
    }

    private JwtDecoder createDecoder(
            SecretKey jwtSecretKey,
            boolean oauth2Enabled,
            String identityJwkSetUri,
            String identityIssuer,
            String identityAudience,
            String machineJwkSetUri,
            String machineIssuer,
            String machineAudience) {
        JwtDecoder legacyDecoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256).build();

        JwtDecoder identityUserDecoder = null;
        JwtDecoder machineDecoder = null;
        if (oauth2Enabled) {
            identityUserDecoder = rs256Decoder(identityJwkSetUri, identityIssuer, identityAudience,
                    "Identity user token audience is not accepted");
            machineDecoder = rs256Decoder(machineJwkSetUri, machineIssuer, machineAudience,
                    "Internal service token audience is not accepted");
        }
        JwtDecoder configuredIdentityUserDecoder = identityUserDecoder;
        JwtDecoder configuredMachineDecoder = machineDecoder;

        return token -> {
            final String algorithm;
            final boolean machineToken;
            try {
                SignedJWT signed = SignedJWT.parse(token);
                algorithm = signed.getHeader().getAlgorithm().getName();
                var claims = signed.getJWTClaimsSet();
                machineToken = claims.getClaim("client_id") != null
                        || claims.getClaim("scope") != null || claims.getClaim("scp") != null;
            } catch (java.text.ParseException exception) {
                throw new JwtException("Invalid JWT compact serialization", exception);
            }

            return switch (algorithm) {
                case "HS256" -> legacyDecoder.decode(token);
                case "RS256" -> {
                    if (machineToken && configuredMachineDecoder != null) {
                        yield configuredMachineDecoder.decode(token);
                    }
                    if (!machineToken && configuredIdentityUserDecoder != null) {
                        yield configuredIdentityUserDecoder.decode(token);
                    }
                    throw new JwtException("RS256 Identity tokens are disabled");
                }
                default -> throw new JwtException("Unsupported JWT signing algorithm");
            };
        };
    }

    private JwtDecoder rs256Decoder(String jwksUri, String issuer, String audience, String audienceError) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwksUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256).build();
        OAuth2TokenValidator<Jwt> audienceValidator = jwt ->
                jwt.getAudience() != null && jwt.getAudience().contains(audience)
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, audienceError, null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer), audienceValidator));
        return decoder;
    }
}
