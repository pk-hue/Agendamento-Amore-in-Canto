package com.pk.agendamento.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pk.agendamento.domain.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor @AllArgsConstructor
@Getter @Setter
@Entity @Builder
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 255)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String senha;

    @Column(nullable = false, name = "role_usuario")
    @Enumerated(EnumType.STRING)
    private UserRole roleUsuario;

    @OneToMany(mappedBy = "usuario", fetch =  FetchType.LAZY)
    private List<Reserva> reservas;

    @JsonIgnore
    @Column(nullable = false, name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
