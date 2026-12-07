package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request payload for linking a verified Google identity to an existing account.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LinkProviderRequest {
    /** Firebase ID token proving the Google identity to link. */
    @NotBlank
    private String firebaseIdToken;
}
