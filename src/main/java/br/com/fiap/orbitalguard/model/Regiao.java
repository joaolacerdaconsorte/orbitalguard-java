package br.com.fiap.orbitalguard.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "TB_REGIAO")
public class Regiao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID_REGIAO")
    private UUID id;

    @Column(name = "NM_REGIAO", nullable = false, length = 150)
    private String nome;

    @Column(name = "ESTADO", nullable = false, length = 2)
    private String estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "BIOMA", length = 30)
    private Bioma bioma;

    @Column(name = "AREA_KM2", precision = 12, scale = 2)
    private BigDecimal areaKm2;

    @Embedded
    private Coordenada coordenada;

    @Enumerated(EnumType.STRING)
    @Column(name = "RISCO_NIVEL", nullable = false, length = 20)
    private NivelAlerta riscoNivel = NivelAlerta.BAIXO;

    @OneToMany(mappedBy = "regiao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Alerta> alertas = new ArrayList<>();

    @OneToMany(mappedBy = "regiao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SensorIot> sensores = new ArrayList<>();

    @OneToMany(mappedBy = "regiao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonitoramentoRegiao> monitoramentos = new ArrayList<>();

    public Regiao() {
    }

    public Regiao(String nome, String estado, Bioma bioma, BigDecimal areaKm2, Coordenada coordenada) {
        this.nome = nome;
        this.estado = estado;
        this.bioma = bioma;
        this.areaKm2 = areaKm2;
        this.coordenada = coordenada;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Bioma getBioma() {
        return bioma;
    }

    public void setBioma(Bioma bioma) {
        this.bioma = bioma;
    }

    public BigDecimal getAreaKm2() {
        return areaKm2;
    }

    public void setAreaKm2(BigDecimal areaKm2) {
        this.areaKm2 = areaKm2;
    }

    public Coordenada getCoordenada() {
        return coordenada;
    }

    public void setCoordenada(Coordenada coordenada) {
        this.coordenada = coordenada;
    }

    public NivelAlerta getRiscoNivel() {
        return riscoNivel;
    }

    public void setRiscoNivel(NivelAlerta riscoNivel) {
        this.riscoNivel = riscoNivel;
    }

    public List<Alerta> getAlertas() {
        return alertas;
    }

    public void setAlertas(List<Alerta> alertas) {
        this.alertas = alertas;
    }

    public List<SensorIot> getSensores() {
        return sensores;
    }

    public void setSensores(List<SensorIot> sensores) {
        this.sensores = sensores;
    }

    public List<MonitoramentoRegiao> getMonitoramentos() {
        return monitoramentos;
    }

    public void setMonitoramentos(List<MonitoramentoRegiao> monitoramentos) {
        this.monitoramentos = monitoramentos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Regiao r)) return false;
        return id != null && Objects.equals(id, r.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
