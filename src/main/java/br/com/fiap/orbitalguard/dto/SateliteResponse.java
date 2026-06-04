package br.com.fiap.orbitalguard.dto;

import br.com.fiap.orbitalguard.model.Agencia;
import br.com.fiap.orbitalguard.model.Satelite;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDate;
import java.util.UUID;

public class SateliteResponse extends RepresentationModel<SateliteResponse> {

    private final UUID id;
    private final String nome;
    private final Agencia agencia;
    private final String orbita;
    private final Double altitudeKm;
    private final LocalDate dataLancamento;
    private final Boolean ativo;

    public SateliteResponse(UUID id, String nome, Agencia agencia, String orbita,
                            Double altitudeKm, LocalDate dataLancamento, Boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.agencia = agencia;
        this.orbita = orbita;
        this.altitudeKm = altitudeKm;
        this.dataLancamento = dataLancamento;
        this.ativo = ativo;
    }

    public static SateliteResponse from(Satelite s) {
        return new SateliteResponse(
                s.getId(),
                s.getNome(),
                s.getAgencia(),
                s.getOrbita(),
                s.getAltitudeKm(),
                s.getDataLancamento(),
                s.getAtivo()
        );
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Agencia getAgencia() {
        return agencia;
    }

    public String getOrbita() {
        return orbita;
    }

    public Double getAltitudeKm() {
        return altitudeKm;
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public Boolean getAtivo() {
        return ativo;
    }
}
