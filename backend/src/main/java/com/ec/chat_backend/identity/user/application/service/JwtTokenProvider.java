package com.ec.chat_backend.identity.user.application.service;

import com.ec.chat_backend.config.JwtProperties;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Issues signed JWT access tokens for authenticated user accounts.
 *
 * <p>Cryptographic material and token lifetimes are supplied through the
 * validated {@link JwtProperties} configuration object.
 */
@Component
public class JwtTokenProvider {

    /** Validated JWT signing configuration shared with the resource-server decoder. */
    private final JwtProperties jwtProperties;

    /**
     * Creates the token provider with the application's validated JWT settings.
     *
     * @param jwtProperties signing secret and token lifetime configuration
     */
    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * Returns the configured access-token lifetime.
     *
     * @return access-token lifetime in seconds
     */
    public long getAccessTokenTtlSeconds() {
        return jwtProperties.accessTokenTtlSeconds();
    }

    /**
     * Creates an HS256-signed access token for the supplied account.
     *
     * @param userAccount account whose identifier and profile claims are embedded
     * @return compact serialized JWT access token
     * @throws IllegalStateException if the token cannot be signed
     */
    public String createAccessToken(UserAccount userAccount) {
        try {
            Instant now = Instant.now();
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(userAccount.getId())
                    .jwtID(UUID.randomUUID().toString())
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plusSeconds(jwtProperties.accessTokenTtlSeconds())))
                    .claim("email", userAccount.getPrimaryEmail())
                    .claim("name", userAccount.getDisplayName())
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build(),
                    claimsSet);
            signedJWT.sign(new MACSigner(jwtProperties.secretKey().getBytes(StandardCharsets.UTF_8)));
            return signedJWT.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to create JWT access token", e);
        }
    }
}
