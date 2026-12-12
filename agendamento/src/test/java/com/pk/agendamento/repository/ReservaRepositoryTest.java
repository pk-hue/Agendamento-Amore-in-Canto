package com.pk.agendamento.repository;

import com.pk.agendamento.domain.Reserva;
import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.Status;
import com.pk.agendamento.domain.enums.Tipo;
import com.pk.agendamento.domain.enums.UserRole;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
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
    @DisplayName("Deve salvar reserva com sucesso aplicando Flyway v1 e v2")
    void deveSalvarReservaComSucesso() {
        Reserva reserva = (criarReserva(
                LocalDateTime.of(2026, 05, 25, 10,0),
                LocalDateTime.of(2026, 05, 27, 10, 0),
                Status.PENDENTE
        ));

        Reserva salva = reservaRepository.saveAndFlush(reserva);

        assertThat(salva.getId()).isNotNull();
        assertThat(salva.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve falhar quando o end_date for menor que o start_date")
    void deveFalaharQuandoDataFinalForInvalida(){
        Reserva reservaInvalida = (criarReserva(
                LocalDateTime.of(2026, 05, 10, 10,0),
                LocalDateTime.of(2026, 05, 8, 10, 0),
                Status.PENDENTE
        ));

        assertThatThrownBy(() -> reservaRepository.saveAndFlush(reservaInvalida))
                .isInstanceOf(org.springframework.dao.InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "{0}: [{1} até {2}] -> conflito esperadp = {3}")
    @DisplayName("Deve validar casos de borda na query de conflito de periodo")
    @CsvSource({
            "Termina exatamente no inicio da reserva base, 2026-05-25T08:00, 2026-05-25T10:00, false",
            "Começa exatemente no fim da reserva base,     2026-05-27T10:00, 2026-05-27T12:00, false",
            "Sobrepoe 1 minuto no inicio,                  2026-05-25T09:00, 2026-05-25T10:01, true",
            "Sobrepoe 1 minuto no fim,                     2026-05-27T09:59, 2026-05-27T11:00, true",
            "Totalmente dentro da reserva base,            2026-05-26T10:00, 2026-05-26T12:00, true",
            "Engloba totalmente a reserva base,            2026-05-25T08:00, 2026-05-27T12:00, true",
            "Mesmo horaio exatado da reserva base,         2026-05-25T10:00, 2026-05-27T10:00, true"
    })
    void deveSalvarReservaComCasosDeBorda(String cenario, LocalDateTime inicioConsulta, LocalDateTime fimConsulta, boolean deveExistirConflito){
        reservaRepository.saveAndFlush(criarReserva(
                LocalDateTime.of(2026, 05, 25, 10, 0),
                LocalDateTime.of(2026, 05, 27, 10, 0),
                Status.APROVADA
        ));

        boolean existeConflito = reservaRepository.existsByPeriodoAndStatusIn(
                inicioConsulta,
                fimConsulta,
                List.of(Status.APROVADA)
        );

        assertThat(existeConflito)
                .as("Cenario: %s", cenario)
                .isEqualTo(deveExistirConflito);
    }

    @ParameterizedTest(name = "Reserva com status {0} no mesmo horário não deve gerar conflito")
    @DisplayName("Reservas pendentes ou canceladas não devem bloquear horário aprovado")
    @CsvSource({
            "PENDENTE",
            "CANCELADA"
    })
    void reservaPendenteOuCanceladaNaoDeveGerarConflito(Status statusExistente) {
        LocalDateTime inicio = LocalDateTime.of(2026, 5, 25, 10, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 5, 25, 12, 0);

        reservaRepository.saveAndFlush(criarReserva(inicio, fim, statusExistente));

        boolean conflito = reservaRepository.existsByPeriodoAndStatusIn(
                inicio,
                fim,
                List.of(Status.APROVADA)
        );

        assertThat(conflito).isFalse();
    }

    private Reserva criarReserva(LocalDateTime startDate, LocalDateTime endDate, Status status) {
        return Reserva.builder()
                .usuario(usuarioPadrao)
                .startDate(startDate)
                .endDate(endDate)
                .status(status)
                .local("Rua taltaltal")
                .tipo(Tipo.SERENATA)
                .build();
    }
}