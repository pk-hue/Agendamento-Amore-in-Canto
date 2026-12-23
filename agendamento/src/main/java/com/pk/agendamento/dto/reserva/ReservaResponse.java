package com.pk.agendamento.dto.reserva;

import com.pk.agendamento.domain.Reserva;
import com.pk.agendamento.domain.enums.Status;
import com.pk.agendamento.domain.enums.Tipo;

import java.time.LocalDateTime;

public record ReservaResponse(
        Long id,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Status status,
        Tipo tipo,
        String local,
        String motivoCancelamento,
        LocalDateTime createdAt,
        UsuarioResumo usuario

) {
    public record  UsuarioResumo(Long id, String nome){}

    public static ReservaResponse fromEntity(Reserva reserva){

        UsuarioResumo usuarioResumo = reserva.getUsuario().getId() != null
                ? new UsuarioResumo(reserva.getUsuario().getId(),  reserva.getUsuario().getNome())
                : null;

        return new ReservaResponse(
                reserva.getId(),
                reserva.getStartDate(),
                reserva.getEndDate(),
                reserva.getStatus(),
                reserva.getTipo(),
                reserva.getLocal(),
                reserva.getMotivoCancelamento(),
                reserva.getCreatedAt(),
                usuarioResumo

        );
    }
}
