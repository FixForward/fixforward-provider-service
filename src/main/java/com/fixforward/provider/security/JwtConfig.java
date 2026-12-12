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
     * HS256 legacy identity tokens, RS256 Identity user tokens (fixforward-api audience),
     * and RS256 machine tokens (fixforward-internal-services audience) use separate validators.
     * The unverified header/claims select a verifier only; the selected decoder verifies the signature.
     */
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            @Value("${fixforward.oauth2.enabled:false}") boolean oauth2Enabled,
            @Value("${fixforward.oauth2.resource-server.jwk-set-uri:http://localhost:8081/oauth2/jwks}") String jwkSetUri,
            @Value("${fixforward.oauth2.resource-server.issuer:http://localhost:8081}") String issuer,
            @Value("${fixforward.oauth2.resource-server.audience:fixforward-internal-services}") String machineAudience,
            @Value("${fixforward.jwt.audience:fixforward-api}") String identityAudience) {
        return createDecoder(jwtSecretKey, oauth2Enabled, jwkSetUri, issuer, machineAudience, identityAudience);
    }

    JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey, boolean oauth2Enabled, String jwkSetUri,
            String issuer, String machineAudience) {
        return createDecoder(jwtSecretKey, oauth2Enabled, jwkSetUri, issuer,
                machineAudience, "fixforward-api");
    }

    private JwtDecoder createDecoder(
            SecretKey jwtSecretKey, boolean oauth2Enabled, String jwkSetUri,
            String issuer, String machineAudience, String identityAudience) {
        JwtDecoder customerDecoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256).build();

        JwtDecoder identityUserDecoder = null;
        JwtDecoder machineDecoder = null;
        if (oauth2Enabled) {
            identityUserDecoder = rs256Decoder(jwkSetUri, issuer, identityAudience,
                    "Identity user token audience is not accepted");
            machineDecoder = rs256Decoder(jwkSetUri, issuer, machineAudience,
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
                case "HS256" -> customerDecoder.decode(token);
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
