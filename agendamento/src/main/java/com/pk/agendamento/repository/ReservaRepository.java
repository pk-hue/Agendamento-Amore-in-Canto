package com.pk.agendamento.repository;

import com.pk.agendamento.domain.Reserva;
import com.pk.agendamento.domain.Usuario;
import com.pk.agendamento.domain.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long>{
    Optional<Reserva> findById(Long id);

    @Query("SELECT COUNT(r) > 0 FROM Reserva r WHERE (:startDate < r.endDate And :endDate > r.startDate) AND r.status IN :statusList")
    boolean existsByPeriodoAndStatusIn(
            @Param("startDate")LocalDateTime startDate,
            @Param("endDate")LocalDateTime endDate,
            @Param("statusList") List<Status> statusList
    );

    List<Reserva> findByUsuarioOrderByCreatedAtAsc(Usuario usuario);
    List<Reserva> findByUsuarioAndStatusOrderByCreatedAtAsc(Usuario usuario, Status status);
}
