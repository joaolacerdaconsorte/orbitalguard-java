package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.Bioma;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.Regiao;
import org.springframework.hateoas.RepresentationModel;

import java.math.BigDecimal;
import java.util.UUID;

public class RegiaoResponse extends RepresentationModel<RegiaoResponse> {

    private final UUID id;
    private final String nome;
    private final String estado;
    private final Bioma bioma;
    private final BigDecimal areaKm2;
    private final Double latitude;
    private final Double longitude;
    private final NivelAlerta riscoNivel;
    private final int totalAlertas;

    public RegiaoResponse(UUID id, String nome, String estado, Bioma bioma, BigDecimal areaKm2,
                          Double latitude, Double longitude, NivelAlerta riscoNivel, int totalAlertas) {
        this.id = id;
        this.nome = nome;
        this.estado = estado;
        this.bioma = bioma;
        this.areaKm2 = areaKm2;
        this.latitude = latitude;
        this.longitude = longitude;
        this.riscoNivel = riscoNivel;
        this.totalAlertas = totalAlertas;
    }

    public static RegiaoResponse from(Regiao r) {
        return new RegiaoResponse(
                r.getId(),
                r.getNome(),
                r.getEstado(),
                r.getBioma(),
                r.getAreaKm2(),
                r.getCoordenada() != null ? r.getCoordenada().getLatitude() : null,
                r.getCoordenada() != null ? r.getCoordenada().getLongitude() : null,
                r.getRiscoNivel(),
                r.getAlertas() != null ? r.getAlertas().size() : 0
        );
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEstado() {
        return estado;
    }

    public Bioma getBioma() {
        return bioma;
    }

    public BigDecimal getAreaKm2() {
        return areaKm2;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public NivelAlerta getRiscoNivel() {
        return riscoNivel;
    }

    public int getTotalAlertas() {
        return totalAlertas;
    }
}
