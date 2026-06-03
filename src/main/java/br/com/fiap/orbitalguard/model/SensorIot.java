package br.com.fiap.orbitalguard.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "TB_SENSOR_IOT")
public class SensorIot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID_SENSOR")
    private UUID id;

    @Column(name = "MODELO", nullable = false, length = 100)
    private String modelo;

    @Column(name = "LOCALIZACAO", length = 200)
    private String localizacao;

    @Embedded
    private Coordenada coordenada;

    @Column(name = "ATIVO", nullable = false)
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_REGIAO", nullable = false)
    private Regiao regiao;

    @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DadoClimatico> dados = new ArrayList<>();

    public SensorIot() {
    }

    public SensorIot(String modelo, String localizacao, Coordenada coordenada, Regiao regiao) {
        this.modelo = modelo;
        this.localizacao = localizacao;
        this.coordenada = coordenada;
        this.regiao = regiao;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public Coordenada getCoordenada() {
        return coordenada;
    }

    public void setCoordenada(Coordenada coordenada) {
        this.coordenada = coordenada;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Regiao getRegiao() {
        return regiao;
    }

    public void setRegiao(Regiao regiao) {
        this.regiao = regiao;
    }

    public List<DadoClimatico> getDados() {
        return dados;
    }

    public void setDados(List<DadoClimatico> dados) {
        this.dados = dados;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SensorIot s)) return false;
        return id != null && Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
