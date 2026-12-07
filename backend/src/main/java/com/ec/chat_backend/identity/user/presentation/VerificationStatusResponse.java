package com.ec.chat_backend.identity.user.presentation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
/**
 * API response describing whether an account email is verified and its current status.
 */
public class VerificationStatusResponse {
    /** Whether the account email has been verified. */
    private boolean verified;
    /** Account or verification status name returned by the service. */
    private String status;
}
