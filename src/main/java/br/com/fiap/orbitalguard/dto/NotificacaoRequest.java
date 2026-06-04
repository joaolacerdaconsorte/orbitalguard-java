package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.CanalNotificacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record NotificacaoRequest(

        @NotBlank(message = "Mensagem é obrigatória")
        @Size(max = 500)
        String mensagem,

        @NotNull(message = "Canal é obrigatório")
        CanalNotificacao canal,

        @NotNull(message = "Usuário é obrigatório")
        UUID usuarioId,

        @NotNull(message = "Alerta é obrigatório")
        UUID alertaId
) {
}
