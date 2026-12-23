package com.pk.agendamento.dto.ususario;

import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioCadastroRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Formato de e-mail iválido.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatório.")
        @Size(min = 8, max = 64, message = "A senha deve ter entre 8 e 64 caracteres.")
        String senha
) {
        public Usuario toEntity(String senhaCriptografada){
                return Usuario.builder()
                        .nome(this.nome)
                        .email(this.email)
                        .senha(senhaCriptografada)
                        .roleUsuario(UserRole.USER)
                        .build();
        }
}
