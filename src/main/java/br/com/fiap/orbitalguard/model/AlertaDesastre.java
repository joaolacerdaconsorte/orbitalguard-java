package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Alerta de desastre já em curso (enchente, deslizamento, queimada de grande porte).
 * Subtipo da hierarquia {@link Alerta} (discriminador DESASTRE).
 */
@Entity
@DiscriminatorValue("DESASTRE")
public class AlertaDesastre extends Alerta {

    @Column(name = "AREA_AFETADA_KM2", precision = 12, scale = 2)
    private BigDecimal areaAfetadaKm2;

    @Column(name = "POPULACAO_ESTIMADA")
    private Integer populacaoEstimada;

    public AlertaDesastre() {
    }

    public AlertaDesastre(TipoAlerta tipo, NivelAlerta nivel, String descricao, LocalDateTime dataHora,
                          Coordenada coordenada, Regiao regiao, Satelite satelite,
                          BigDecimal areaAfetadaKm2, Integer populacaoEstimada) {
        super(tipo, nivel, descricao, dataHora, coordenada, regiao, satelite);
        this.areaAfetadaKm2 = areaAfetadaKm2;
        this.populacaoEstimada = populacaoEstimada;
    }

    @Override
    public String getCategoria() {
        return "DESASTRE";
    }

    public BigDecimal getAreaAfetadaKm2() {
        return areaAfetadaKm2;
    }

    public void setAreaAfetadaKm2(BigDecimal areaAfetadaKm2) {
        this.areaAfetadaKm2 = areaAfetadaKm2;
    }

    public Integer getPopulacaoEstimada() {
        return populacaoEstimada;
    }

    public void setPopulacaoEstimada(Integer populacaoEstimada) {
        this.populacaoEstimada = populacaoEstimada;
    }
}
