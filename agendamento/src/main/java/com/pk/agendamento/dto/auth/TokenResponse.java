package com.pk.agendamento.dto.auth;

public record TokenResponse(
        String token,
        String tipo
) {
    public TokenResponse(String token){
        this(token, "Bearer");
    }
}
