package br.com.fiap.orbitalguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SensorRequest(

        @NotBlank(message = "Modelo é obrigatório")
        @Size(max = 100)
        String modelo,

        @Size(max = 200)
        String localizacao,

        Double latitude,

        Double longitude,

        @NotNull(message = "Região é obrigatória")
        UUID regiaoId
) {
}
