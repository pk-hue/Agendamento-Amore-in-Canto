package com.pk.agendamento.repository;

import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("Deve busca usuario com sucesso usando o lower")
    void deveBuscuarUsuarioComLower(){
        Usuario usuario = usuarioRepository.save(
                Usuario.builder().nome("Pedro").email("macaco@gmail.com").senha("macaco123").roleUsuario(UserRole.USER).build()
        );

        String emailMaiusculo = "MACACO@GMAIL.COM";

        boolean existEmailSemLower = usuarioRepository.existsByEmail(emailMaiusculo);
        boolean existEmailComLower = usuarioRepository.existsByEmailIgnoreCase(usuario.getEmail());

        assertThat(existEmailComLower).isTrue();
        assertThat(existEmailSemLower).isFalse();
    }

    @Test
    void existsByEmail() {
    }
}