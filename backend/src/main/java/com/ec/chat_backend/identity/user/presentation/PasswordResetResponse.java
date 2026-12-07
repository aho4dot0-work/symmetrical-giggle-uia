package com.ec.chat_backend.identity.user.presentation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * API response containing the identifier of a newly created password-reset request.
 */
public class PasswordResetResponse {
    /** Reset-request identifier required for OTP verification and password replacement. */
    private String requestId;
}
