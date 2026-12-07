package com.ec.chat_backend.identity.user.presentation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationStatusResponse {
    private boolean verified;
    private String status;
}
