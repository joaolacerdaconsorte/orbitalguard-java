package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Request unificado de alerta. O campo {@code categoria} define qual subtipo da
 * hierarquia será criado (CLIMATICO ou DESASTRE) e quais campos extras se aplicam.
 */
public record AlertaRequest(

        @NotNull(message = "Categoria é obrigatória")
        @Pattern(regexp = "CLIMATICO|DESASTRE", message = "Categoria deve ser CLIMATICO ou DESASTRE")
        String categoria,

        @NotNull(message = "Tipo é obrigatório")
        TipoAlerta tipo,

        @NotNull(message = "Nível é obrigatório")
        NivelAlerta nivel,

        @Size(max = 500)
        String descricao,

        LocalDateTime dataHora,

        Double latitude,

        Double longitude,

        @NotNull(message = "Região é obrigatória")
        UUID regiaoId,

        UUID sateliteId,

        // --- Campos específicos de AlertaClimatico ---
        BigDecimal temperaturaC,
        BigDecimal umidadePerc,

        // --- Campos específicos de AlertaDesastre ---
        BigDecimal areaAfetadaKm2,
        Integer populacaoEstimada
) {
}
