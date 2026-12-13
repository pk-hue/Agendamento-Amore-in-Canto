package com.pk.agendamento.repository;

import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Optional;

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

    private Usuario usuarioPadrao;

    @BeforeEach
    void setUp(){
        usuarioPadrao = usuarioRepository.save(new Usuario().builder()
                .nome("Pedro")
                .email("macaco@gmail.com")
                .senha("macaco123")
                .roleUsuario(UserRole.USER)
                .build()
        );
    }

    @Test
    @DisplayName("Deve busca usuario com sucesso usando o lower")
    void deveBuscuarUsuarioComLower(){

        Optional<Usuario> resultadoTudoMaiusculo = usuarioRepository.findByEmailIgnoreCase("MACACO@GMAIL.COM");
        Optional<Usuario> resultadoTudoMisto = usuarioRepository.findByEmailIgnoreCase("MaCacO@GMail.CoM");
        boolean existeMaiusculo = usuarioRepository.existsByEmailIgnoreCase("MACACO@GMAIL.COM");

        assertThat(resultadoTudoMaiusculo).isPresent();
        assertThat(resultadoTudoMisto.get().getId()).isEqualTo(usuarioPadrao.getId());
        assertThat(existeMaiusculo).isTrue();
    }

}