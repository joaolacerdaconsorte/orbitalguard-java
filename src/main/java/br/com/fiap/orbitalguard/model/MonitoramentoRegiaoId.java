package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Chave composta (modelagem avançada — @EmbeddedId) da associação N:N
 * entre Usuario e Regiao representada por {@link MonitoramentoRegiao}.
 */
@Embeddable
public class MonitoramentoRegiaoId implements Serializable {

    @Column(name = "ID_USUARIO")
    private UUID usuarioId;

    @Column(name = "ID_REGIAO")
    private UUID regiaoId;

    public MonitoramentoRegiaoId() {
    }

    public MonitoramentoRegiaoId(UUID usuarioId, UUID regiaoId) {
        this.usuarioId = usuarioId;
        this.regiaoId = regiaoId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public UUID getRegiaoId() {
        return regiaoId;
    }

    public void setRegiaoId(UUID regiaoId) {
        this.regiaoId = regiaoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MonitoramentoRegiaoId that)) return false;
        return Objects.equals(usuarioId, that.usuarioId) && Objects.equals(regiaoId, that.regiaoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, regiaoId);
    }
}
