package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.SensorIot;
import org.springframework.hateoas.RepresentationModel;

import java.util.UUID;

public class SensorResponse extends RepresentationModel<SensorResponse> {

    private final UUID id;
    private final String modelo;
    private final String localizacao;
    private final Double latitude;
    private final Double longitude;
    private final Boolean ativo;
    private final UUID regiaoId;
    private final String regiaoNome;

    public SensorResponse(UUID id, String modelo, String localizacao, Double latitude, Double longitude,
                          Boolean ativo, UUID regiaoId, String regiaoNome) {
        this.id = id;
        this.modelo = modelo;
        this.localizacao = localizacao;
        this.latitude = latitude;
        this.longitude = longitude;
        this.ativo = ativo;
        this.regiaoId = regiaoId;
        this.regiaoNome = regiaoNome;
    }

    public static SensorResponse from(SensorIot s) {
        return new SensorResponse(
                s.getId(),
                s.getModelo(),
                s.getLocalizacao(),
                s.getCoordenada() != null ? s.getCoordenada().getLatitude() : null,
                s.getCoordenada() != null ? s.getCoordenada().getLongitude() : null,
                s.getAtivo(),
                s.getRegiao() != null ? s.getRegiao().getId() : null,
                s.getRegiao() != null ? s.getRegiao().getNome() : null
        );
    }

    public UUID getId() {
        return id;
    }

    public String getModelo() {
        return modelo;
    }

    public String getLocalizacao() {
        return localizacao;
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
}
