# Diagrama de Classes — OrbitalGuard (Java Advanced)

Entidades de domínio e a hierarquia de herança dos alertas.

```mermaid
classDiagram
    class Coordenada {
        <<Embeddable>>
        Double latitude
        Double longitude
    }

    class Usuario {
        UUID id
        String username
        String passwordHash
        Role role
        String nome
        String email
        PerfilUsuario perfil
        Boolean ativo
        LocalDate dataCadastro
    }

    class Regiao {
        UUID id
        String nome
        String estado
        Bioma bioma
        BigDecimal areaKm2
        Coordenada coordenada
        NivelAlerta riscoNivel
    }

    class Satelite {
        UUID id
        String nome
        Agencia agencia
        String orbita
        Double altitudeKm
        LocalDate dataLancamento
        Boolean ativo
    }

    class Alerta {
        <<abstract>>
        UUID id
        TipoAlerta tipo
        NivelAlerta nivel
        String descricao
        LocalDateTime dataHora
        Coordenada coordenada
        Boolean ativo
        getCategoria()*
    }
    class AlertaClimatico {
        BigDecimal temperaturaC
        BigDecimal umidadePerc
    }
    class AlertaDesastre {
        BigDecimal areaAfetadaKm2
        Integer populacaoEstimada
    }

    class SensorIot {
        UUID id
        String modelo
        String localizacao
        Coordenada coordenada
        Boolean ativo
    }
    class DadoClimatico {
        UUID id
        BigDecimal temperatura
        BigDecimal umidade
        BigDecimal pressao
        BigDecimal velocidadeVento
        LocalDateTime dataHora
    }
    class Notificacao {
        UUID id
        String mensagem
        CanalNotificacao canal
        Boolean enviada
        LocalDateTime dataEnvio
    }
    class MonitoramentoRegiao {
        MonitoramentoRegiaoId id
        LocalDate dataInicio
        Boolean receberAlertas
    }

    Alerta <|-- AlertaClimatico
    Alerta <|-- AlertaDesastre
    Regiao "1" --> "*" Alerta
    Satelite "1" --> "*" Alerta
    Regiao "1" --> "*" SensorIot
    SensorIot "1" --> "*" DadoClimatico
    Usuario "1" --> "*" Notificacao
    Alerta "1" --> "*" Notificacao
    Usuario "*" --> "*" Regiao : MonitoramentoRegiao
    Regiao *-- Coordenada
    SensorIot *-- Coordenada
    Alerta *-- Coordenada
```
