package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.AlertaClimatico;
import br.com.fiap.orbitalguard.model.AlertaDesastre;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class AlertaResponse extends RepresentationModel<AlertaResponse> {

    private final UUID id;
    private final String categoria;
    private final TipoAlerta tipo;
    private final NivelAlerta nivel;
    private final String descricao;
    private final LocalDateTime dataHora;
    private final Double latitude;
    private final Double longitude;
    private final Boolean ativo;
    private final UUID regiaoId;
    private final String regiaoNome;
    private final UUID sateliteId;
    private final String sateliteNome;

    // Campos específicos por subtipo (nulos quando não se aplicam)
    private final BigDecimal temperaturaC;
    private final BigDecimal umidadePerc;
    private final BigDecimal areaAfetadaKm2;
    private final Integer populacaoEstimada;

    private AlertaResponse(Builder b) {
        this.id = b.id;
        this.categoria = b.categoria;
        this.tipo = b.tipo;
        this.nivel = b.nivel;
        this.descricao = b.descricao;
        this.dataHora = b.dataHora;
        this.latitude = b.latitude;
        this.longitude = b.longitude;
        this.ativo = b.ativo;
        this.regiaoId = b.regiaoId;
        this.regiaoNome = b.regiaoNome;
        this.sateliteId = b.sateliteId;
        this.sateliteNome = b.sateliteNome;
        this.temperaturaC = b.temperaturaC;
        this.umidadePerc = b.umidadePerc;
        this.areaAfetadaKm2 = b.areaAfetadaKm2;
        this.populacaoEstimada = b.populacaoEstimada;
    }

    public static AlertaResponse from(Alerta a) {
        Builder b = new Builder()
                .id(a.getId())
                .categoria(a.getCategoria())
                .tipo(a.getTipo())
                .nivel(a.getNivel())
                .descricao(a.getDescricao())
                .dataHora(a.getDataHora())
                .ativo(a.getAtivo());

        if (a.getCoordenada() != null) {
            b.latitude(a.getCoordenada().getLatitude());
            b.longitude(a.getCoordenada().getLongitude());
        }
        if (a.getRegiao() != null) {
            b.regiaoId(a.getRegiao().getId());
            b.regiaoNome(a.getRegiao().getNome());
        }
        if (a.getSatelite() != null) {
            b.sateliteId(a.getSatelite().getId());
            b.sateliteNome(a.getSatelite().getNome());
        }
        if (a instanceof AlertaClimatico c) {
            b.temperaturaC(c.getTemperaturaC());
            b.umidadePerc(c.getUmidadePerc());
        } else if (a instanceof AlertaDesastre d) {
            b.areaAfetadaKm2(d.getAreaAfetadaKm2());
            b.populacaoEstimada(d.getPopulacaoEstimada());
        }
        return new AlertaResponse(b);
    }

    public UUID getId() {
        return id;
    }

    public String getCategoria() {
        return categoria;
    }

    public TipoAlerta getTipo() {
        return tipo;
    }

    public NivelAlerta getNivel() {
        return nivel;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public UUID getRegiaoId() {
        return regiaoId;
    }

    public String getRegiaoNome() {
        return regiaoNome;
    }

    public UUID getSateliteId() {
        return sateliteId;
    }

    public String getSateliteNome() {
        return sateliteNome;
    }

    public BigDecimal getTemperaturaC() {
        return temperaturaC;
    }

    public BigDecimal getUmidadePerc() {
        return umidadePerc;
    }

    public BigDecimal getAreaAfetadaKm2() {
        return areaAfetadaKm2;
    }

    public Integer getPopulacaoEstimada() {
        return populacaoEstimada;
    }

    private static class Builder {
        private UUID id;
        private String categoria;
        private TipoAlerta tipo;
        private NivelAlerta nivel;
        private String descricao;
        private LocalDateTime dataHora;
        private Double latitude;
        private Double longitude;
        private Boolean ativo;
        private UUID regiaoId;
        private String regiaoNome;
        private UUID sateliteId;
        private String sateliteNome;
        private BigDecimal temperaturaC;
        private BigDecimal umidadePerc;
        private BigDecimal areaAfetadaKm2;
        private Integer populacaoEstimada;

        Builder id(UUID v) { this.id = v; return this; }
        Builder categoria(String v) { this.categoria = v; return this; }
        Builder tipo(TipoAlerta v) { this.tipo = v; return this; }
        Builder nivel(NivelAlerta v) { this.nivel = v; return this; }
        Builder descricao(String v) { this.descricao = v; return this; }
        Builder dataHora(LocalDateTime v) { this.dataHora = v; return this; }
        Builder latitude(Double v) { this.latitude = v; return this; }
        Builder longitude(Double v) { this.longitude = v; return this; }
        Builder ativo(Boolean v) { this.ativo = v; return this; }
        Builder regiaoId(UUID v) { this.regiaoId = v; return this; }
        Builder regiaoNome(String v) { this.regiaoNome = v; return this; }
        Builder sateliteId(UUID v) { this.sateliteId = v; return this; }
        Builder sateliteNome(String v) { this.sateliteNome = v; return this; }
        Builder temperaturaC(BigDecimal v) { this.temperaturaC = v; return this; }
        Builder umidadePerc(BigDecimal v) { this.umidadePerc = v; return this; }
        Builder areaAfetadaKm2(BigDecimal v) { this.areaAfetadaKm2 = v; return this; }
        Builder populacaoEstimada(Integer v) { this.populacaoEstimada = v; return this; }
    }
}
