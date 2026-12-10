package com.pk.agendamento.repository;

import com.pk.agendamento.domain.Reserva;
import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.Status;
import com.pk.agendamento.domain.enums.Tipo;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ReservaRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("Deve salvar reserva com sucesso aplicando Flyway v1 e v2")
    void deveSalvarReservaComSucesso() {
        Usuario usuario = usuarioRepository.save(
                Usuario.builder().nome("Pedro").email("macaco@gmail.com").senha("macaco123").roleUsuario(UserRole.USER).build()
        );

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setStartDate(LocalDateTime.of(2026, 5, 25, 10, 0));
        reserva.setEndDate(LocalDateTime.of(2026, 5, 27, 10, 0));
        reserva.setStatus(Status.PENDENTE);
        reserva.setLocal("Rua taltaltal");
        reserva.setTipo(Tipo.SERENATA);

        Reserva salva = reservaRepository.save(reserva);

        assertThat(salva.getId()).isNotNull();
        assertThat(salva.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve falhar quando o end_date for menor que o start_date")
    void deveFalaharQuandoDataFinalForInvalida(){
        Usuario usuario = usuarioRepository.save(
                Usuario.builder().nome("Pedro").email("macaco@gmail.com").senha("macaco123").roleUsuario(UserRole.USER).build()
        );

        Reserva reservaInvalida = new Reserva();
        reservaInvalida.setUsuario(usuario);
        reservaInvalida.setStartDate(LocalDateTime.of(2026, 5, 25, 10, 0));
        reservaInvalida.setEndDate(LocalDateTime.of(2026, 5, 25, 8, 0));
        reservaInvalida.setStatus(Status.APROVADA);
        reservaInvalida.setLocal("Rua taltaltal");
        reservaInvalida.setTipo(Tipo.SERENATA);

        assertThatThrownBy(() -> reservaRepository.saveAndFlush(reservaInvalida))
                .isInstanceOf(org.springframework.dao.InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Deve salvar reserva passando com os casos de borsa")
    void deveSalvarReservaComCasosDeBorda(){
        Usuario usuario = usuarioRepository.save(
                Usuario.builder().nome("Pedro").email("macaco@gmail.com").senha("macaco123").roleUsuario(UserRole.USER).build()
        );

        Reserva reservaBase = criarReserva(usuario,
                LocalDateTime.of(2026, 5, 25, 10, 0),
                LocalDateTime.of(2026, 5, 27, 10, 0)
        );

        reservaRepository.saveAndFlush(reservaBase);


        Reserva reservaBordaAntes = criarReserva(usuario,
                LocalDateTime.of(2026, 5, 25, 8, 0),
                LocalDateTime.of(2026, 5, 25, 10, 0)
        );

        Reserva reservaBordaDepois = criarReserva(usuario,
                LocalDateTime.of(2026, 5, 27, 10, 0),
                LocalDateTime.of(2026, 5, 27, 12, 0)
        );

        Reserva salvaAntes = reservaRepository.saveAndFlush(reservaBordaAntes);
        Reserva salvaDepois = reservaRepository.saveAndFlush(reservaBordaDepois);

        assertThat(salvaAntes.getId()).isNotNull();
        assertThat(salvaDepois.getId()).isNotNull();
    }

    @Test
    @DisplayName("Reserva pendente ou cancelada no mesmo não deve dar conflito")
    void reservaPendeteOuCanceladaNaoDaramConflito(){
        Usuario usuario = usuarioRepository.save(
                Usuario.builder().nome("Pedro").email("macaco@gmail.com").senha("macaco123").roleUsuario(UserRole.USER).build()
        );

        Reserva resservaPendente = criarReserva(usuario,
                LocalDateTime.of(2026, 5, 25, 10, 0),
                LocalDateTime.of(2026, 5, 25, 12, 0));
        resservaPendente.setStatus(Status.PENDENTE);
        reservaRepository.saveAndFlush(resservaPendente);

        Reserva reservaCancelada = criarReserva(usuario,
                LocalDateTime.of(2026, 5, 27, 14, 0),
                LocalDateTime.of(2026, 5, 27, 16, 0));
        reservaCancelada.setStatus(Status.CANCELADA);
        reservaRepository.saveAndFlush(reservaCancelada);

        List<Status> statusQueBloqueiam = List.of(Status.APROVADA);

        boolean conflitoPendente = reservaRepository.existsByPeriodoAndStatusIn(
                LocalDateTime.of(2026, 5, 25, 10, 0),
                LocalDateTime.of(2026, 5, 25, 12, 0),
                statusQueBloqueiam
        );

        boolean conflitoCancelada = reservaRepository.existsByPeriodoAndStatusIn(
                LocalDateTime.of(2026, 5, 25, 14, 0),
                LocalDateTime.of(2026, 5, 25, 16, 0),
                statusQueBloqueiam
        );

        assertThat(conflitoPendente).isFalse();
        assertThat(conflitoCancelada).isFalse();

    }

    private Reserva criarReserva(Usuario usuario, LocalDateTime of, LocalDateTime of1) {
        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setStartDate(of);
        reserva.setEndDate(of1);
        reserva.setStatus(Status.PENDENTE);
        reserva.setLocal("Rua taltaltal");
        reserva.setTipo(Tipo.SERENATA);

        return  reserva;
    }
}