package com.pk.agendamento.dto.ususario;

import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.UserRole;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        UserRole role
) {
    public static UsuarioResponse fromEntity(Usuario usuario){
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRoleUsuario()
        );
    }
}
