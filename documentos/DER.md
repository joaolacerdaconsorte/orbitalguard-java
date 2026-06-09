# DER — OrbitalGuard (Java Advanced)

Diagrama Entidade-Relacionamento das tabelas geradas pela API (JPA/Hibernate).

```mermaid
erDiagram
    TB_USUARIO ||--o{ TB_NOTIFICACAO : recebe
    TB_USUARIO ||--o{ TB_MONITORAMENTO_REGIAO : monitora
    TB_REGIAO  ||--o{ TB_MONITORAMENTO_REGIAO : monitorada_por
    TB_REGIAO  ||--o{ TB_ALERTA : possui
    TB_REGIAO  ||--o{ TB_SENSOR_IOT : contem
    TB_SATELITE ||--o{ TB_ALERTA : origina
    TB_SENSOR_IOT ||--o{ TB_DADO_CLIMATICO : gera
    TB_ALERTA  ||--o{ TB_NOTIFICACAO : dispara

    TB_USUARIO {
        uuid ID_USUARIO PK
        string USERNAME UK
        string PASSWORD_HASH
        string ROLE
        string NM_USUARIO
        string EMAIL UK
        string PERFIL
        boolean ATIVO
        date DT_CADASTRO
    }
    TB_REGIAO {
        uuid ID_REGIAO PK
        string NM_REGIAO
        string ESTADO
        string BIOMA
        decimal AREA_KM2
        double LATITUDE
        double LONGITUDE
        string RISCO_NIVEL
    }
    TB_SATELITE {
        uuid ID_SATELITE PK
        string NM_SATELITE UK
        string AGENCIA
        string ORBITA
        double ALTITUDE_KM
        date DT_LANCAMENTO
        boolean ATIVO
    }
    TB_ALERTA {
        uuid ID_ALERTA PK
        string CATEGORIA "discriminador (CLIMATICO/DESASTRE)"
        string TIPO
        string NIVEL
        string DESCRICAO
        datetime DT_HORA
        double LATITUDE
        double LONGITUDE
        boolean ATIVO
        uuid ID_REGIAO FK
        uuid ID_SATELITE FK
        decimal TEMPERATURA_C "AlertaClimatico"
        decimal UMIDADE_PERC "AlertaClimatico"
        decimal AREA_AFETADA_KM2 "AlertaDesastre"
        int POPULACAO_ESTIMADA "AlertaDesastre"
    }
    TB_SENSOR_IOT {
        uuid ID_SENSOR PK
        string MODELO
        string LOCALIZACAO
        double LATITUDE
        double LONGITUDE
        boolean ATIVO
        uuid ID_REGIAO FK
    }
    TB_DADO_CLIMATICO {
        uuid ID_DADO PK
        decimal TEMPERATURA
        decimal UMIDADE
        decimal PRESSAO
        decimal VELOCIDADE_VENTO
        datetime DT_LEITURA
        uuid ID_SENSOR FK
    }
    TB_NOTIFICACAO {
        uuid ID_NOTIFICACAO PK
        string MENSAGEM
        string CANAL
        boolean ENVIADA
        datetime DT_ENVIO
        uuid ID_USUARIO FK
        uuid ID_ALERTA FK
    }
    TB_MONITORAMENTO_REGIAO {
        uuid ID_USUARIO PK,FK
        uuid ID_REGIAO PK,FK
        date DT_INICIO
        boolean RECEBER_ALERTAS
    }
```

## Relacionamentos

| De | Para | Cardinalidade |
|---|---|---|
| Regiao | Alerta | 1:N |
| Satelite | Alerta | 1:N |
| Regiao | SensorIot | 1:N |
| SensorIot | DadoClimatico | 1:N |
| Usuario | Notificacao | 1:N |
| Alerta | Notificacao | 1:N |
| Usuario | Regiao | **N:N** (via `TB_MONITORAMENTO_REGIAO`, chave composta) |

`TB_ALERTA` usa herança **SINGLE_TABLE**: uma única tabela física com a coluna
discriminadora `CATEGORIA` separando `AlertaClimatico` de `AlertaDesastre`.
