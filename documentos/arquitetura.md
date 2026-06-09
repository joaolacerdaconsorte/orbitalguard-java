# Arquitetura da API — OrbitalGuard (Java Advanced)

A API segue uma arquitetura em camadas clássica do ecossistema Spring, com
separação clara de responsabilidades. O fluxo de uma requisição é sempre:

```
Cliente (App Mobile / Dashboard / Swagger)
        │  HTTP + JWT (Bearer)
        ▼
[ JwtAuthFilter ]  ──► valida o token e popula o SecurityContext
        ▼
[ Controller ]     ──► recebe DTO Request, valida (@Valid), monta a resposta + links HATEOAS
        ▼
[ Service ]        ──► regra de negócio, transações, cache, orquestração
        ▼
[ Repository ]     ──► Spring Data JPA (JpaRepository) + JPQL
        ▼
[ Banco H2 ]       ──► em memória, modo Oracle, criado no startup (create-drop)
```

## Camadas

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Apresentação | `controller` | Endpoints REST, verbos HTTP, status codes, HATEOAS, paginação |
| Transferência | `dto` | `record` de entrada (Request) e classes `RepresentationModel` de saída (Response) |
| Negócio | `service` | Regras, validações de domínio, `@Transactional`, `@Cacheable`/`@CacheEvict` |
| Persistência | `repository` | Interfaces `JpaRepository` com query methods e `@Query` (JPQL) |
| Domínio | `model` | Entidades JPA, enums, `@Embeddable`, herança |
| Segurança | `security` | `JwtService`, `JwtAuthFilter`, `UserDetailsService` |
| Configuração | `config` | `SecurityConfig`, `OpenApiConfig`, `DataInitializer` (seed) |
| Erros | `exception` | Exceções de domínio + `GlobalExceptionHandler` (respostas padronizadas) |

## Decisões de projeto

- **DTOs com Java Records** nas entradas garantem imutabilidade e código enxuto.
- **Responses com HATEOAS** (`RepresentationModel`) entregam links de navegação (self, coleção, sub-recursos).
- **Tratamento global de exceções** centraliza o formato de erro (`ErrorResponse` com timestamp, status, path e erros de campo).
- **Segurança stateless com JWT**: sem sessão; cada request carrega o token.
- **Cache simples** do Spring nas listagens/buscas mais acessadas, com invalidação na escrita.
- **H2 em memória** para facilitar a correção (sobe sem infra), em modo de compatibilidade Oracle.

## Modelagem avançada (requisito da disciplina)

- **Herança**: `Alerta` (abstrata, `SINGLE_TABLE`) → `AlertaClimatico` / `AlertaDesastre`.
- **`@Embeddable`**: `Coordenada` (latitude/longitude) reutilizada em `Regiao`, `SensorIot` e `Alerta`.
- **Chave composta (`@EmbeddedId`)**: `MonitoramentoRegiaoId` na associação N:N `Usuario` × `Regiao` (`MonitoramentoRegiao`).
- **Múltiplas tabelas**: 8 entidades relacionadas (`TB_*`).
