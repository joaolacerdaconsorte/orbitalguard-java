package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Alerta gerado a partir de leituras climáticas (temperatura/umidade).
 * Subtipo da hierarquia {@link Alerta} (discriminador CLIMATICO).
 */
@Entity
@DiscriminatorValue("CLIMATICO")
public class AlertaClimatico extends Alerta {

    @Column(name = "TEMPERATURA_C", precision = 5, scale = 2)
    private BigDecimal temperaturaC;

    @Column(name = "UMIDADE_PERC", precision = 5, scale = 2)
    private BigDecimal umidadePerc;

    public AlertaClimatico() {
    }

    public AlertaClimatico(TipoAlerta tipo, NivelAlerta nivel, String descricao, LocalDateTime dataHora,
                           Coordenada coordenada, Regiao regiao, Satelite satelite,
                           BigDecimal temperaturaC, BigDecimal umidadePerc) {
        super(tipo, nivel, descricao, dataHora, coordenada, regiao, satelite);
        this.temperaturaC = temperaturaC;
        this.umidadePerc = umidadePerc;
    }

    @Override
    public String getCategoria() {
        return "CLIMATICO";
    }

    public BigDecimal getTemperaturaC() {
        return temperaturaC;
    }

    public void setTemperaturaC(BigDecimal temperaturaC) {
        this.temperaturaC = temperaturaC;
    }

    public BigDecimal getUmidadePerc() {
        return umidadePerc;
    }

    public void setUmidadePerc(BigDecimal umidadePerc) {
        this.umidadePerc = umidadePerc;
    }
}
