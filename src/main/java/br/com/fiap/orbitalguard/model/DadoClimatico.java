package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "TB_DADO_CLIMATICO")
public class DadoClimatico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID_DADO")
    private UUID id;

    @Column(name = "TEMPERATURA", precision = 5, scale = 2)
    private BigDecimal temperatura;

    @Column(name = "UMIDADE", precision = 5, scale = 2)
    private BigDecimal umidade;

    @Column(name = "PRESSAO", precision = 7, scale = 2)
    private BigDecimal pressao;

    @Column(name = "VELOCIDADE_VENTO", precision = 6, scale = 2)
    private BigDecimal velocidadeVento;

    @Column(name = "DT_LEITURA", nullable = false)
    private LocalDateTime dataHora;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_SENSOR", nullable = false)
    private SensorIot sensor;

    public DadoClimatico() {
    }

    public DadoClimatico(BigDecimal temperatura, BigDecimal umidade, BigDecimal pressao,
                         BigDecimal velocidadeVento, LocalDateTime dataHora, SensorIot sensor) {
        this.temperatura = temperatura;
        this.umidade = umidade;
        this.pressao = pressao;
        this.velocidadeVento = velocidadeVento;
        this.dataHora = dataHora;
        this.sensor = sensor;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(BigDecimal temperatura) {
        this.temperatura = temperatura;
    }

    public BigDecimal getUmidade() {
        return umidade;
    }

    public void setUmidade(BigDecimal umidade) {
        this.umidade = umidade;
    }

    public BigDecimal getPressao() {
        return pressao;
    }

    public void setPressao(BigDecimal pressao) {
        this.pressao = pressao;
    }

    public BigDecimal getVelocidadeVento() {
        return velocidadeVento;
    }

    public void setVelocidadeVento(BigDecimal velocidadeVento) {
        this.velocidadeVento = velocidadeVento;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public SensorIot getSensor() {
        return sensor;
    }

    public void setSensor(SensorIot sensor) {
        this.sensor = sensor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DadoClimatico d)) return false;
        return id != null && Objects.equals(id, d.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
