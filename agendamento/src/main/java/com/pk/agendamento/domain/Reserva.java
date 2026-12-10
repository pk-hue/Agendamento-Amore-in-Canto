package com.pk.agendamento.domain;

import com.pk.agendamento.domain.enums.Status;
import com.pk.agendamento.domain.enums.Tipo;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor @AllArgsConstructor
@Getter @Setter
@Entity @Builder
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "start_date")
    private LocalDateTime startDate;

    @Column(nullable = false, name = "end_date")
    private LocalDateTime endDate;

    @Column(nullable = true, length = 255)
    private String motivoCancelamento;

    @ManyToOne(fetch =  FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Tipo tipo;

    @Column(nullable = false, length = 150)
    private String local;

    @Column(nullable = false, name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        validarDatas();
    }

    @PreUpdate
    public void PreUpdate(){
        validarDatas();
    }

    private void validarDatas() {
        if (startDate != null && endDate != null && !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("A data final deve ser posterior à data inicial.");
        }
    }
}
