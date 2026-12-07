package com.ec.chat_backend.identity.user.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BindLocalRequest {

    @NotBlank
    private String username;

    @NotBlank
    @Size(min = 8)
    private String password;
}
