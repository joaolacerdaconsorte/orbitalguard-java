package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.CanalNotificacao;
import br.com.fiap.orbitalguard.model.Notificacao;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.UUID;

public class NotificacaoResponse extends RepresentationModel<NotificacaoResponse> {

    private final UUID id;
    private final String mensagem;
    private final CanalNotificacao canal;
    private final Boolean enviada;
    private final LocalDateTime dataEnvio;
    private final UUID usuarioId;
    private final String usuarioNome;
    private final UUID alertaId;

    public NotificacaoResponse(UUID id, String mensagem, CanalNotificacao canal, Boolean enviada,
                               LocalDateTime dataEnvio, UUID usuarioId, String usuarioNome, UUID alertaId) {
        this.id = id;
        this.mensagem = mensagem;
        this.canal = canal;
        this.enviada = enviada;
        this.dataEnvio = dataEnvio;
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.alertaId = alertaId;
    }

    public static NotificacaoResponse from(Notificacao n) {
        return new NotificacaoResponse(
                n.getId(),
                n.getMensagem(),
                n.getCanal(),
                n.getEnviada(),
                n.getDataEnvio(),
                n.getUsuario() != null ? n.getUsuario().getId() : null,
                n.getUsuario() != null ? n.getUsuario().getNome() : null,
                n.getAlerta() != null ? n.getAlerta().getId() : null
        );
    }

    public UUID getId() {
        return id;
    }

    public String getMensagem() {
        return mensagem;
    }

    public CanalNotificacao getCanal() {
        return canal;
    }

    public Boolean getEnviada() {
        return enviada;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public String getUsuarioNome() {
        return usuarioNome;
    }

    public UUID getAlertaId() {
        return alertaId;
    }
}
