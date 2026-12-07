package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * Request payload for creating an account through a verified Google identity.
 */
public class RegisterGoogleRequest {
    /** Firebase ID token used to verify the Google identity. */
    @NotBlank
    private String firebaseIdToken;
    
    @NotBlank
    /** Initial user-facing display name. */
    private String displayName;
    
    /** Optional requested public username. */
    private String username;
    /** Optional client-provided device identifier for the initial session. */
    private String deviceId;
    /** Optional client and device description. */
    private String deviceInfo;
    /** Client IP address associated with registration. */
    private String ip;
}
