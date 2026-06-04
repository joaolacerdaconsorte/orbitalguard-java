package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.Agencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SateliteRequest(

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 100)
        String nome,

        @NotNull(message = "Agência é obrigatória")
        Agencia agencia,

        @Size(max = 50)
        String orbita,

        @Positive(message = "Altitude deve ser positiva")
        Double altitudeKm,

        @PastOrPresent(message = "Data de lançamento não pode ser futura")
        LocalDate dataLancamento
) {
}
