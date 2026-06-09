# OrbitalGuard API REST

**Global Solution FIAP 2026/1 — Java Advanced**
Tema: Economia Espacial
Turma: 2TDSPW

Repositório público: https://github.com/joaolacerdaconsorte/orbitalguard-java

## Equipe

| Nome | RM | Turma |
|---|---|---|
| João Vitor Lacerda | 565565 | 2TDSPW |
| Kauan Vieira de Lima | 565403 | 2TDSPW |
| Murillo Fernandes Carapia | 564969 | 2TDSPW |

## Sobre a solução

O **OrbitalGuard** é uma plataforma de monitoramento climático e prevenção de desastres
que conecta dados de satélites (NASA, ESA, INPE) com sensores IoT terrestres para gerar
alertas precoces de enchentes, secas, queimadas e tempestades no Brasil. Esta API é o
núcleo backend da solução: ela guarda regiões monitoradas, satélites, sensores, leituras
climáticas, alertas e notificações, e expõe tudo via REST com segurança JWT.

A ideia central não é só um CRUD: a API aplica regras de negócio (ex.: recalcular o nível
de risco de uma região conforme a quantidade de alertas críticos ativos) e organiza os
dados num histórico útil para agricultores e equipes de defesa civil.

Esta entrega cobre a disciplina de **Java Advanced**. As demais disciplinas da Global
Solution (.NET, DevOps, Database Oracle, IoT, Mobile, TOGAF) consomem/estendem este mesmo
domínio.

## Tecnologias usadas

- Java 21
- Spring Boot 3.3.5
- Gradle com wrapper
- Spring Web
- Spring Data JPA
- H2 Database (em memória)
- Bean Validation
- Spring Security com JWT (jjwt)
- Swagger/OpenAPI (springdoc)
- HATEOAS
- Cache simples do Spring

## Como rodar

Precisa ter Java 21 instalado. Não precisa instalar o Gradle, porque o projeto usa o wrapper.

No Windows:

```bash
gradlew.bat bootRun
```

No Linux/macOS:

```bash
./gradlew bootRun
```

A API sobe na porta 8080. Quando inicia, ela cria as tabelas e carrega dados de teste
(seed) automaticamente.

Links úteis (local):

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 Console: http://localhost:8080/h2-console
- JDBC do H2: `jdbc:h2:mem:orbitalguard`
- usuário do H2: `sa` — senha: vazio

## Login

Dois usuários já vêm carregados:

| Usuário | Senha | Perfil |
|---|---|---|
| admin | admin123 | ADMIN |
| user | user123 | USER |

Login:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

As rotas de `/auth`, Swagger e H2 Console ficam liberadas. As rotas de `/api/**` exigem
o token Bearer retornado no login:

```bash
curl http://localhost:8080/api/alertas \
  -H "Authorization: Bearer SEU_TOKEN"
```

## Principais rotas

Recursos com CRUD completo:

- `/api/regioes`
- `/api/satelites`
- `/api/alertas`
- `/api/sensores`
- `/api/dados-climaticos`
- `/api/usuarios`
- `/api/notificacoes`

Padrão usado nos recursos:

| Método | Exemplo | Retorno esperado |
|---|---|---|
| GET | `/api/alertas` | lista paginada |
| GET | `/api/alertas/{id}` | registro ou 404 |
| POST | `/api/alertas` | 201 Created |
| PUT | `/api/alertas/{id}` | registro atualizado |
| DELETE | `/api/alertas/{id}` | 204 No Content |

Rotas de consulta e regra de negócio:

| Rota | O que faz |
|---|---|
| `GET /api/regioes/{id}/alertas` | alertas de uma região |
| `GET /api/sensores/{id}/dados-climaticos` | leituras de um sensor |
| `GET /api/alertas?tipo=ENCHENTE&nivel=CRITICO&regiaoId=&ativo=true` | alertas com filtros |
| `PATCH /api/alertas/{id}/desativar` | encerra um alerta e recalcula o risco da região |
| `GET /api/notificacoes?usuarioId=&enviada=false` | notificações filtradas |
| `PATCH /api/notificacoes/{id}/marcar-enviada` | marca notificação como enviada |
| `GET /api/usuarios/{id}/monitoramentos` | regiões que o usuário monitora (N:N) |
| `POST /api/usuarios/{id}/monitoramentos/{regiaoId}` | passa a monitorar uma região |

As listagens aceitam paginação, ordenação e filtros por parâmetro:

```text
GET /api/regioes?page=0&size=10&sort=nome,asc
GET /api/alertas?nivel=CRITICO
GET /api/satelites?agencia=NASA&ativo=true
```

## Modelagem avançada

A aplicação atende ao requisito de modelagem avançada da disciplina:

- **Herança** — `Alerta` é uma entidade abstrata (`@Inheritance(SINGLE_TABLE)`) com a coluna
  discriminadora `CATEGORIA`, especializada em `AlertaClimatico` (temperatura/umidade) e
  `AlertaDesastre` (área afetada/população estimada).
- **`@Embeddable`** — `Coordenada` (latitude/longitude) é reaproveitada em `Regiao`,
  `SensorIot` e `Alerta`.
- **Chave composta (`@EmbeddedId`)** — `MonitoramentoRegiaoId` modela a associação **N:N**
  entre `Usuario` e `Regiao` (entidade `MonitoramentoRegiao`, com atributos próprios).
- **Múltiplas tabelas** — 8 entidades relacionadas (`TB_REGIAO`, `TB_SATELITE`, `TB_ALERTA`,
  `TB_SENSOR_IOT`, `TB_DADO_CLIMATICO`, `TB_USUARIO`, `TB_NOTIFICACAO`, `TB_MONITORAMENTO_REGIAO`).

## O que foi usado para atender a entrega

- Arquitetura REST em camadas (controller → service → repository → model)
- Verbos HTTP corretos, HTTP Status Code e **HATEOAS** (links nas respostas)
- Entidades JPA relacionadas (1:N e N:N) + herança + `@Embeddable` + chave composta
- Repositories com Spring Data JPA, query methods e JPQL
- DTOs de entrada com **Java Records** e validação com **Spring Validation**
- DTOs de saída com `RepresentationModel` (HATEOAS)
- **Spring Security + JWT** (autenticação stateless, BCrypt)
- Tratamento global de exceções com respostas padronizadas
- Paginação, ordenação e busca por parâmetros
- Cache com `@Cacheable` / `@CacheEvict`
- **Swagger/OpenAPI** documentando todos os endpoints
- **CORS** configurado
- Seed de dados no startup (`DataInitializer`)

## Arquitetura

```text
orbitalguard-java/
  build.gradle
  settings.gradle
  gradlew / gradlew.bat
  README.md
  integrantes.txt
  documentos/
  src/main/java/br/com/fiap/orbitalguard/
    OrbitalguardApplication.java
    config/        # SecurityConfig, OpenApiConfig, DataInitializer
    controller/    # endpoints REST
    dto/           # Request (records) + Response (HATEOAS)
    exception/     # exceções de domínio + handler global
    model/         # entidades JPA, enums, Embeddable, herança
    repository/    # JpaRepository + JPQL
    security/      # JwtService, JwtAuthFilter, UserDetailsService
    service/       # regras de negócio
  src/main/resources/application.yml
```

Veja os diagramas e detalhes na pasta [`documentos/`](documentos):

| Arquivo | Conteúdo |
|---|---|
| `arquitetura.md` | explicação das camadas da API |
| `DER.md` | diagrama entidade-relacionamento (Mermaid) |
| `diagrama-classes.md` | diagrama de classes das entidades |
| `cronograma.md` | divisão das atividades da equipe |
| `orbitalguard.postman_collection.json` | collection do Postman para testar a API |

## Testes

Os endpoints podem ser testados via Swagger UI, pela collection do Postman em `documentos/`,
ou via `curl`. Exemplo de fluxo completo (criar um alerta climático):

```bash
# 1) login e captura do token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}" | jq -r .token)

# 2) pega o id de uma região
REGIAO=$(curl -s "http://localhost:8080/api/regioes" \
  -H "Authorization: Bearer $TOKEN" | jq -r '.content[0].id')

# 3) cria um alerta climático na região
curl -X POST http://localhost:8080/api/alertas \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"categoria\":\"CLIMATICO\",\"tipo\":\"TEMPESTADE\",\"nivel\":\"ALTO\",
       \"descricao\":\"Chuva forte\",\"regiaoId\":\"$REGIAO\",
       \"temperaturaC\":26.5,\"umidadePerc\":90.0}"
```

Validações testadas: 401 sem token, 400 em payload inválido, 404 em id inexistente,
201 na criação, 204 na remoção.

## Links da entrega

- **Repositório GitHub:** https://github.com/joaolacerdaconsorte/orbitalguard-java
- **Deploy (URL pública):** `[INSERIR LINK DO DEPLOY]`
- **Documentação Swagger (deploy):** `[INSERIR LINK DO DEPLOY]/swagger-ui.html`
- **Vídeo de apresentação (até 10 min):** `[INSERIR LINK DO VÍDEO YOUTUBE]`
- **Vídeo Pitch (até 3 min):** `[INSERIR LINK DO PITCH YOUTUBE]`
