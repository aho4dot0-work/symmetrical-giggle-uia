package com.ec.chat_backend.identity.user.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Domain value containing the encoded secret material required to verify a credential.
 *
 * <p>The raw password or one-time secret is never stored in this object.
 */
@Getter
@Setter
@Builder
public class Credential {
    /** One-way encoded secret hash. */
    private String passwordHash;
    /** Salt used by the selected password-hashing algorithm. */
    private String salt;
    /** Identifier of the hashing algorithm used to create the hash. */
    private String algorithm;
}
