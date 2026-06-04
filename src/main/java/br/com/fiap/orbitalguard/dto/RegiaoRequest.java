package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.Bioma;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegiaoRequest(

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150)
        String nome,

        @NotBlank(message = "Estado (UF) é obrigatório")
        @Size(min = 2, max = 2, message = "Estado deve ter 2 letras (UF)")
        String estado,

        @NotNull(message = "Bioma é obrigatório")
        Bioma bioma,

        @DecimalMin(value = "0.0", inclusive = false, message = "Área deve ser positiva")
        BigDecimal areaKm2,

        Double latitude,

        Double longitude
) {
}
