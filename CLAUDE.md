# CLAUDE.md - Contexto do Projeto ToComFome

## Visao Geral

**ToComFome** - Sistema de Pedido Online para Restaurante.
Tech Challenge Fase 3 da FIAP PosTech - Arquitetura de Software com Java.
Repositorio: https://github.com/danilobossanova/ToComFome

## Arquitetura

- **Padrao**: Hexagonal (Ports & Adapters) com DDD Tactical Patterns
- **Comunicacao sincrona**: REST (entre cliente e servicos, e entre pedido-service e restaurante-service)
- **Comunicacao assincrona**: Apache Kafka (pedido -> pagamento -> pedido)
- **Resiliencia**: Resilience4j (Circuit Breaker, Retry, Timeout, Fallback)
- **Seguranca**: JWT com 4 roles (TI, DONO_RESTAURANTE, FUNCIONARIO, CLIENTE)
- **IDs**: UUID v7 em todas as entidades (RFC 9562)
- **Multi-tenancy**: Dono do restaurante so gerencia seus proprios dados

## Stack Tecnologica

| Tecnologia | Versao |
|---|---|
| Java | 21 (LTS) |
| Spring Boot | 3.3.5 |
| Spring Security | 6.x + JWT |
| Spring Cloud Gateway | 4.x (WebFlux) |
| PostgreSQL | 16 |
| Apache Kafka | Confluent 7.5.0 |
| Resilience4j | 2.2.0 |
| Flyway | Migrations |
| MapStruct | 1.5.5 |
| springdoc-openapi | 2.6.0 |
| jjwt | 0.12.6 |
| uuid-creator | 6.0.0 |
| JaCoCo | >= 80% cobertura |
| Docker Compose | Orquestracao |

## Microsservicos

| Servico | Porta | Database | Descricao |
|---|---|---|---|
| api-gateway | 8080 | - | Spring Cloud Gateway + JWT Filter |
| auth-service | 8081 | auth_db | Registro, login, JWT, gestao de usuarios |
| restaurante-service | 8082 | restaurante_db | CRUD restaurante + produtos, multi-tenant |
| pedido-service | 8083 | pedido_db | Pedidos + Kafka events + validacao cardapio |
| pagamento-service | 8084 | pagamento_db | Pagamento + Resilience4j + worker reprocessamento |
| procpag (externo) | 8089 | - | Servico dos professores (eventualmente disponivel) |

## Estrutura de Pacotes (Hexagonal)

```
src/main/java/com/fiap/{servico}/
  domain/
    entity/              # Entidades de dominio (puro Java, ZERO framework)
    valueobject/         # Value Objects (Email, Role, StatusPedido, UuidV7)
    exception/           # Exceptions de dominio (DomainException, NotFound, etc.)
  application/
    port/
      input/             # Portas de entrada (interfaces dos use cases)
      output/            # Portas de saida (interfaces de repositorio, mensageria, HTTP)
    usecase/             # Implementacoes dos use cases
    dto/                 # Commands, Responses, Events (Java Records)
  adapter/
    inbound/
      web/               # REST Controllers + DTOs com Bean Validation
      web/dto/           # Request DTOs (@Valid, @NotBlank, etc.)
      messaging/         # Kafka Consumers
    outbound/
      persistence/       # JPA Entities, Repositories, MapStruct Mappers
      messaging/         # Kafka Producers
      http/              # HTTP Clients (RestTemplate, Resilience4j)
    config/              # SecurityConfig, KafkaConfig, BeanConfig, OpenApiConfig
```

## Regra de Ouro

**Domain e Application NUNCA importam Spring, JPA, Kafka ou qualquer framework.**

```
adapter --> application --> domain
(Spring)    (puro Java)    (puro Java)
```

- Bean Validation (@Valid, @NotBlank): SOMENTE em DTOs na camada adapter/inbound/web/dto/
- Dominio valida via construtores e metodos de negocio (throw DomainException)
- JPA entities ficam em adapter/outbound/persistence/ (NUNCA em domain/)

## Roles e Permissoes

| Role | Permissoes |
|---|---|
| TI | Admin geral. CRUD tudo |
| DONO_RESTAURANTE | CRUD do SEU restaurante + produtos. Cadastra funcionarios |
| FUNCIONARIO | Opera pedidos. Consulta produtos. NAO cria/exclui produtos |
| CLIENTE | Consulta cardapios, cria pedidos, consulta seus pedidos |

## Endpoints Reais Implementados

### auth-service (:8081)
- POST /auth/register - Registrar usuario (publico)
- POST /auth/login - Login, retorna JWT (publico)
- POST /auth/funcionarios - Cadastrar funcionario (DONO_RESTAURANTE)

### restaurante-service (:8082)
- POST /restaurantes - Criar restaurante (DONO_RESTAURANTE)
- PUT /restaurantes/{id} - Atualizar restaurante (DONO_RESTAURANTE, dono)
- GET /restaurantes/{id} - Buscar por ID (publico)
- GET /restaurantes - Listar todos (publico, paginado)
- GET /restaurantes/{id}/cardapio - Cardapio = produtos publicados (publico)
- POST /restaurantes/{restauranteId}/produtos - Criar produto (DONO_RESTAURANTE)
- PUT /restaurantes/{restauranteId}/produtos/{produtoId} - Atualizar (DONO_RESTAURANTE)
- PATCH /restaurantes/{restauranteId}/produtos/{produtoId}/publicar - Publicar (DONO_RESTAURANTE)
- PATCH /restaurantes/{restauranteId}/produtos/{produtoId}/despublicar - Despublicar (DONO_RESTAURANTE)
- DELETE /restaurantes/{restauranteId}/produtos/{produtoId} - Soft delete (DONO_RESTAURANTE)
- GET /restaurantes/{restauranteId}/produtos - Listar produtos (DONO/FUNCIONARIO)
- GET /restaurantes/{restauranteId}/produtos/{produtoId} - Buscar por ID

### pedido-service (:8083)
- POST /pedidos - Criar pedido (CLIENTE, valida cardapio via HTTP)
- PUT /pedidos/{id}/confirmar - Confirmar pedido (CLIENTE, publica pedido.criado)
- GET /pedidos/{id} - Buscar por ID (CLIENTE ve so seus, TI ve todos)
- GET /pedidos - Listar pedidos (CLIENTE ve so seus, TI ve todos, paginado)

### pagamento-service (:8084) - servico interno via Kafka
- Consome pedido.criado -> processa pagamento via procpag:8089
- Publica pagamento.aprovado ou pagamento.pendente
- Worker @Scheduled reprocessa pendentes a cada 30s

## Kafka Topics

| Topic | Producer | Consumer |
|---|---|---|
| pedido.criado | pedido-service | pagamento-service |
| pagamento.aprovado | pagamento-service | pedido-service |
| pagamento.pendente | pagamento-service | pedido-service + worker |

## Fluxo Principal

```
1. Cliente POST /auth/register + POST /auth/login (obtem JWT)
2. Dono POST /restaurantes + POST /restaurantes/{id}/produtos + PATCH .../publicar
3. Cliente GET /restaurantes/{id}/cardapio (ve produtos publicados)
4. Cliente POST /pedidos (com itens do cardapio, valida via HTTP)
5. Pedido salvo como AGUARDANDO_CONFIRMACAO
6. Cliente PUT /pedidos/{id}/confirmar -> CONFIRMADO + publica pedido.criado
7. pagamento-service consome pedido.criado
8. Chama procpag:8089 com Resilience4j
9. OK -> APROVADO + publica pagamento.aprovado -> pedido atualiza PAGO
10. FALHA -> PENDENTE + publica pagamento.pendente -> pedido marca PENDENTE_PAGAMENTO
11. Worker reprocessa pendentes quando procpag volta
```

## Maquina de Estados do Pedido

```
AGUARDANDO_CONFIRMACAO -> CONFIRMADO -> PAGO
                                    -> PENDENTE_PAGAMENTO -> PAGO
```

## Resilience4j (pagamento-service -> procpag)

- Circuit Breaker: slidingWindow=5, failureRate=50%, wait=30s
- Retry: maxAttempts=3, waitDuration=2s, backoff exponencial
- Timeout: 5s
- Fallback: marca PENDENTE + publica pagamento.pendente

## Git

- **Flow**: main (producao) -> develop (integracao) -> feature/* (features)
- **Commits**: Conventional Commits (feat:, fix:, docs:, test:, chore:)
- **NUNCA commit como Claude**. Sempre como:
  ```
  git config user.name "Danilo Fernando"
  git config user.email "danilo.bossanova@hotmail.com"
  ```

## Comandos

```bash
# Subir tudo
docker compose up -d

# Rebuild apos mudancas
docker compose build <servico> && docker compose up -d <servico>

# Logs de um servico
docker compose logs -f <servico>

# Swagger UI
http://localhost:808X/swagger-ui/index.html

# Health check
curl http://localhost:808X/actuator/health
```

## Testes

```bash
# Rodar testes de um servico (precisa Java 21 local ou usar Docker)
cd <servico> && mvn clean verify

# Ver relatorio JaCoCo
open <servico>/target/site/jacoco/index.html
```

## ADRs

Documentacao em `docs/adr/`:
- ADR-001: Hexagonal Architecture
- ADR-002: Kafka Async Communication
- ADR-003: Resilience4j
- ADR-004: JWT Authentication
- ADR-005: UUID v7
