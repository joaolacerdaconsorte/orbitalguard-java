package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Associação N:N (com atributos próprios) entre Usuario e Regiao: indica
 * quais regiões cada usuário acompanha. Usa chave composta {@link MonitoramentoRegiaoId}.
 */
@Entity
@Table(name = "TB_MONITORAMENTO_REGIAO")
public class MonitoramentoRegiao {

    @EmbeddedId
    private MonitoramentoRegiaoId id = new MonitoramentoRegiaoId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("usuarioId")
    @JoinColumn(name = "ID_USUARIO")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("regiaoId")
    @JoinColumn(name = "ID_REGIAO")
    private Regiao regiao;

    @Column(name = "DT_INICIO", nullable = false)
    private LocalDate dataInicio = LocalDate.now();

    @Column(name = "RECEBER_ALERTAS", nullable = false)
    private Boolean receberAlertas = true;

    public MonitoramentoRegiao() {
    }

    public MonitoramentoRegiao(Usuario usuario, Regiao regiao) {
        this.usuario = usuario;
        this.regiao = regiao;
        this.id = new MonitoramentoRegiaoId(usuario.getId(), regiao.getId());
    }

    public MonitoramentoRegiaoId getId() {
        return id;
    }

    public void setId(MonitoramentoRegiaoId id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public Boolean getReceberAlertas() {
        return receberAlertas;
    }

    public void setReceberAlertas(Boolean receberAlertas) {
        this.receberAlertas = receberAlertas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MonitoramentoRegiao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
