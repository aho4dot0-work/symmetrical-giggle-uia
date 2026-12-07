package com.ec.chat_backend.identity.user.presentation;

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
 * API response containing the new account identifier and canonical email address.
 */
public class RegisterLocalResponse {
    /** Identifier of the newly created account. */
    private String userAccountId;
    /** Canonical primary email address stored for the account. */
    private String primaryEmail;
}
