package br.com.fiap.orbitalguard.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record DadoClimaticoRequest(

        BigDecimal temperatura,

        BigDecimal umidade,

        BigDecimal pressao,

        BigDecimal velocidadeVento,

        LocalDateTime dataHora,

        @NotNull(message = "Sensor é obrigatório")
        UUID sensorId
) {
}
