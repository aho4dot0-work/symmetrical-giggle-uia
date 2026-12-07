package com.ec.chat_backend.identity.user.presentation;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload containing the profile fields that may be changed by the account owner.
 *
 * <p>Nullable fields indicate values that the client did not include in the update.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateUserProfileRequest {
    /** Replacement display name, when supplied. */
    private String displayName;
    /** Replacement public username, when supplied. */
    private String username;
    /** Replacement professional status, when supplied. */
    private String professionalStatus;
    /** Replacement profile biography, when supplied. */
    private String bio;
    /** Replacement contact phone number, when supplied. */
    private String phoneNumber;
    /** Replacement user-provided location, when supplied. */
    private String location;
    /** Replacement avatar URL, when supplied. */
    private String avatarUrl;
    /** Replacement public-profile visibility setting, when supplied. */
    private Boolean publicProfile;
}
