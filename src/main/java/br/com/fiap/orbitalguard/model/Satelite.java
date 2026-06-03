package br.com.fiap.orbitalguard.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "TB_SATELITE")
public class Satelite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID_SATELITE")
    private UUID id;

    @Column(name = "NM_SATELITE", nullable = false, unique = true, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "AGENCIA", nullable = false, length = 20)
    private Agencia agencia;

    @Column(name = "ORBITA", length = 50)
    private String orbita;

    @Column(name = "ALTITUDE_KM")
    private Double altitudeKm;

    @Column(name = "DT_LANCAMENTO")
    private LocalDate dataLancamento;

    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;

    @OneToMany(mappedBy = "satelite")
    private List<Alerta> alertas = new ArrayList<>();

    public Satelite() {
    }

    public Satelite(String nome, Agencia agencia, String orbita, Double altitudeKm, LocalDate dataLancamento) {
        this.nome = nome;
        this.agencia = agencia;
        this.orbita = orbita;
        this.altitudeKm = altitudeKm;
        this.dataLancamento = dataLancamento;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Agencia getAgencia() {
        return agencia;
    }

    public void setAgencia(Agencia agencia) {
        this.agencia = agencia;
    }

    public String getOrbita() {
        return orbita;
    }

    public void setOrbita(String orbita) {
        this.orbita = orbita;
    }

    public Double getAltitudeKm() {
        return altitudeKm;
    }

    public void setAltitudeKm(Double altitudeKm) {
        this.altitudeKm = altitudeKm;
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(LocalDate dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public List<Alerta> getAlertas() {
        return alertas;
    }

    public void setAlertas(List<Alerta> alertas) {
        this.alertas = alertas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Satelite s)) return false;
        return id != null && Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
