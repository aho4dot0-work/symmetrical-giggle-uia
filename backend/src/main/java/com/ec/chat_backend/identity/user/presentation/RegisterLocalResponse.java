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
public class RegisterLocalResponse {
    private String userAccountId;
    private String primaryEmail;
}
