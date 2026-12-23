package com.pk.agendamento.dto.reserva;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ReservaRequest(
      @NotBlank(message = "A data de início é obrigatória.")
      @Future(message = "A data de início deve estar no futuro.")
      LocalDateTime startDate,

      @NotBlank(message = "A data de termino é obrigatoria.")
      @Future(message = "A data de termino deve estar no futuro.")
      LocalDateTime endDate,

      @NotBlank(message = "O local é obrigatório.")
      @Size(max = 150, message = "O local deve ter no maxímo 150 caracteres.")
      String local
) {
}
