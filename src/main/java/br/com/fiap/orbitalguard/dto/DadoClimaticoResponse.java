package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.DadoClimatico;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class DadoClimaticoResponse extends RepresentationModel<DadoClimaticoResponse> {

    private final UUID id;
    private final BigDecimal temperatura;
    private final BigDecimal umidade;
    private final BigDecimal pressao;
    private final BigDecimal velocidadeVento;
    private final LocalDateTime dataHora;
    private final UUID sensorId;
    private final String sensorModelo;

    public DadoClimaticoResponse(UUID id, BigDecimal temperatura, BigDecimal umidade, BigDecimal pressao,
                                 BigDecimal velocidadeVento, LocalDateTime dataHora, UUID sensorId, String sensorModelo) {
        this.id = id;
        this.temperatura = temperatura;
        this.umidade = umidade;
        this.pressao = pressao;
        this.velocidadeVento = velocidadeVento;
        this.dataHora = dataHora;
        this.sensorId = sensorId;
        this.sensorModelo = sensorModelo;
    }

    public static DadoClimaticoResponse from(DadoClimatico d) {
        return new DadoClimaticoResponse(
                d.getId(),
                d.getTemperatura(),
                d.getUmidade(),
                d.getPressao(),
                d.getVelocidadeVento(),
                d.getDataHora(),
                d.getSensor() != null ? d.getSensor().getId() : null,
                d.getSensor() != null ? d.getSensor().getModelo() : null
        );
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getTemperatura() {
        return temperatura;
    }

    public BigDecimal getUmidade() {
        return umidade;
    }

    public BigDecimal getPressao() {
        return pressao;
    }

    public BigDecimal getVelocidadeVento() {
        return velocidadeVento;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public UUID getSensorId() {
        return sensorId;
    }

    public String getSensorModelo() {
        return sensorModelo;
    }
}
