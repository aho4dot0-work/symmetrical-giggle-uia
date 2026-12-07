package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request payload for signing in with a Firebase-verified Google identity.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GoogleSignInRequest {
    /** Firebase ID token proving the external Google identity. */
    @NotBlank
    private String firebaseIdToken;
    /** Optional client-provided device identifier for the new session. */
    private String deviceId;
    /** Optional client and device description. */
    private String deviceInfo;
    /** Client IP address associated with the sign-in request. */
    private String ip;
}
