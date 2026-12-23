package com.pk.agendamento.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "A senha é obrigatporia.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        String senha
) {}

