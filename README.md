# 🍔 ToComFome - Sistema de Pedido Online para Restaurante

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?style=flat-square&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-7.5-black?style=flat-square&logo=apachekafka)
![Resilience4j](https://img.shields.io/badge/Resilience4j-2.2-red?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker)

> **Tech Challenge Fase 3** - FIAP PosTech | Arquitetura de Software com Java

Sistema de pedidos online para restaurantes com arquitetura de microsservicos, comunicacao assincrona via Kafka, resiliencia com Resilience4j e seguranca com JWT.

---

## Sumario

- [Sobre o Projeto](#sobre-o-projeto)
- [Arquitetura](#arquitetura)
- [Microsservicos](#microsservicos)
- [Stack Tecnologica](#stack-tecnologica)
- [Pre-requisitos](#pre-requisitos)
- [Como Executar](#como-executar)
- [Swagger UI](#swagger-ui)
- [Endpoints da API](#endpoints-da-api)
- [Fluxo de Negocio](#fluxo-de-negocio)
- [Eventos Kafka](#eventos-kafka)
- [Resiliencia](#resiliencia)
- [ADRs](#adrs---architecture-decision-records)
- [Equipe](#equipe)

---

## Sobre o Projeto

O **ToComFome** permite que:

- **Donos de restaurante** cadastrem seus estabelecimentos, gerenciem produtos e publiquem cardapios
- **Funcionarios** operem pedidos dos clientes
- **Clientes** consultem cardapios, facam pedidos e acompanhem o status
- **TI** administre todo o sistema

O processamento de pagamentos e realizado de forma assincrona via Kafka, com estrategia de resiliencia (Circuit Breaker + Retry + Timeout + Fallback) para lidar com a indisponibilidade do servico externo de pagamento.

---

## Arquitetura

O sistema utiliza **Arquitetura Hexagonal (Ports & Adapters)** combinada com **padroes taticos de DDD**.

```
                          +------------------+
                          |   API Gateway    |
                          |     (:8080)      |
                          +--------+---------+
                                   |
           +-----------------------+-----------------------+
           |                       |                       |
 +---------v--------+   +----------v---------+   +---------v--------+
 |  auth-service    |   | restaurante-service|   |  pedido-service  |
 |    (:8081)       |   |     (:8082)        |   |    (:8083)       |
 |                  |   |                    |   |                  |
 | - Registro       |   | - CRUD Restaurante |   | - CRUD Pedidos   |
 | - Login (JWT)    |   | - CRUD Produtos    |   | - Confirmar      |
 | - Funcionarios   |   | - Cardapio         |   | - Kafka Producer |
 +------------------+   +----------+---------+   +--------+---------+
                                   |                       |
                          HTTP (validar cardapio)    Kafka: pedido.criado
                                   |                       |
                                   +           +-----------v-----------+
                                               | pagamento-service    |
                                               |      (:8084)         |
                                               |                      |
                                               | - Resilience4j       |
                                               | - Worker reprocess.  |
                                               | - Kafka Pub/Sub      |
                                               +----------+-----------+
                                                          |
                                                  +-------v--------+
                                                  |    procpag     |
                                                  | (:8089 externo)|
                                                  +----------------+
```

### Estrutura Interna (Hexagonal)

```
domain/           Entidades e Value Objects (puro Java, ZERO framework)
application/      Ports (input/output), Use Cases, DTOs
adapter/          Controllers, JPA Repositories, Kafka, HTTP Clients, Config
```

> **Regra de ouro**: `domain/` e `application/` nunca importam Spring, JPA ou Kafka.

---

## Microsservicos

| Servico | Porta | Database | Descricao |
|---|---|---|---|
| **api-gateway** | 8080 | - | Roteamento e validacao JWT centralizada |
| **auth-service** | 8081 | auth_db | Registro, login, JWT, gestao de usuarios |
| **restaurante-service** | 8082 | restaurante_db | CRUD restaurante + produtos + cardapio (multi-tenant) |
| **pedido-service** | 8083 | pedido_db | Pedidos + validacao de cardapio + Kafka events |
| **pagamento-service** | 8084 | pagamento_db | Pagamento + Resilience4j + worker reprocessamento |
| **procpag** (externo) | 8089 | - | Servico externo de pagamento (fornecido pelos professores) |

---

## Stack Tecnologica

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 21 (LTS) |
| Framework | Spring Boot 3.3.5 |
| Seguranca | Spring Security 6 + JWT (jjwt 0.12.6) |
| API Gateway | Spring Cloud Gateway 4.x (WebFlux) |
| Banco de Dados | PostgreSQL 16 (1 banco por servico) |
| Migrations | Flyway |
| Mensageria | Apache Kafka (Confluent 7.5.0) |
| Resiliencia | Resilience4j 2.2.0 (Circuit Breaker, Retry, Timeout) |
| Mapeamento | MapStruct 1.5.5 |
| IDs | UUID v7 (uuid-creator 6.0.0) |
| Documentacao | springdoc-openapi 2.6.0 (Swagger UI) |
| Testes | JUnit 5, Mockito, AssertJ, JaCoCo (>= 80%) |
| Containers | Docker + Docker Compose |
| Build | Maven |

---

## Pre-requisitos

- [Docker Desktop](https://docs.docker.com/get-docker/) >= 24.0
- [Docker Compose](https://docs.docker.com/compose/) >= 2.20

> **Nota**: Nao e necessario ter Java ou Maven instalado localmente. Tudo compila e roda dentro do Docker.

---

## Como Executar

### 1. Clonar o repositorio

```bash
git clone https://github.com/danilobossanova/ToComFome.git
cd ToComFome
```

### 2. Subir todo o ambiente

```bash
docker compose up -d
```

> Aguarde ~60 segundos para todos os servicos iniciarem (Postgres e Kafka precisam estar healthy primeiro).

### 3. Verificar status

```bash
docker compose ps
```

Todos os 9 containers devem estar com status **Up**.

### 4. Parar o ambiente

```bash
docker compose down
```

### 5. Rebuild apos mudancas no codigo

```bash
docker compose build <nome-do-servico>
docker compose up -d <nome-do-servico>
```

---

## Swagger UI

Cada servico tem documentacao interativa acessivel pelo browser:

| Servico | Swagger UI |
|---|---|
| Auth | http://localhost:8081/swagger-ui/index.html |
| Restaurante | http://localhost:8082/swagger-ui/index.html |
| Pedido | http://localhost:8083/swagger-ui/index.html |
| Pagamento | http://localhost:8084/swagger-ui/index.html |
| Procpag (externo) | http://localhost:8089/openapi.yml |

---

## Endpoints da API

### Auth Service (`:8081`)

| Metodo | Endpoint | Descricao | Acesso |
|---|---|---|---|
| POST | `/auth/register` | Registrar usuario | Publico |
| POST | `/auth/login` | Login (retorna JWT) | Publico |
| POST | `/auth/funcionarios` | Cadastrar funcionario | DONO_RESTAURANTE |

### Restaurante Service (`:8082`)

| Metodo | Endpoint | Descricao | Acesso |
|---|---|---|---|
| POST | `/restaurantes` | Criar restaurante | DONO_RESTAURANTE |
| PUT | `/restaurantes/{id}` | Atualizar restaurante | DONO_RESTAURANTE (dono) |
| GET | `/restaurantes/{id}` | Buscar por ID | Publico |
| GET | `/restaurantes` | Listar todos (paginado) | Publico |
| GET | `/restaurantes/{id}/cardapio` | Cardapio (produtos publicados) | Publico |
| POST | `/restaurantes/{id}/produtos` | Criar produto | DONO_RESTAURANTE (dono) |
| PUT | `/restaurantes/{id}/produtos/{pid}` | Atualizar produto | DONO_RESTAURANTE (dono) |
| PATCH | `/restaurantes/{id}/produtos/{pid}/publicar` | Publicar produto | DONO_RESTAURANTE (dono) |
| PATCH | `/restaurantes/{id}/produtos/{pid}/despublicar` | Despublicar produto | DONO_RESTAURANTE (dono) |
| DELETE | `/restaurantes/{id}/produtos/{pid}` | Soft delete produto | DONO_RESTAURANTE (dono) |
| GET | `/restaurantes/{id}/produtos` | Listar produtos | DONO/FUNCIONARIO |
| GET | `/restaurantes/{id}/produtos/{pid}` | Buscar produto | Autenticado |

### Pedido Service (`:8083`)

| Metodo | Endpoint | Descricao | Acesso |
|---|---|---|---|
| POST | `/pedidos` | Criar pedido | CLIENTE |
| PUT | `/pedidos/{id}/confirmar` | Confirmar pedido | CLIENTE (dono do pedido) |
| GET | `/pedidos/{id}` | Buscar por ID | CLIENTE (seus) / TI (todos) |
| GET | `/pedidos` | Listar pedidos (paginado) | CLIENTE (seus) / TI (todos) |

### Pagamento Service (`:8084`) - Servico Interno

O pagamento-service nao expoe endpoints REST para clientes. Ele opera via Kafka:

- **Consome**: `pedido.criado` -> processa pagamento via procpag
- **Publica**: `pagamento.aprovado` ou `pagamento.pendente`
- **Worker**: reprocessa pagamentos pendentes a cada 30 segundos

---

## Fluxo de Negocio

### Cadastro e Configuracao

```
1. Dono se registra:     POST /auth/register {role: "DONO_RESTAURANTE"}
2. Dono faz login:       POST /auth/login -> JWT
3. Dono cria restaurante: POST /restaurantes
4. Dono cria produtos:   POST /restaurantes/{id}/produtos
5. Dono publica produtos: PATCH /restaurantes/{id}/produtos/{pid}/publicar
```

### Pedido e Pagamento

```
6. Cliente se registra:  POST /auth/register {role: "CLIENTE"}
7. Cliente faz login:    POST /auth/login -> JWT
8. Cliente ve cardapio:  GET /restaurantes/{id}/cardapio
9. Cliente cria pedido:  POST /pedidos -> AGUARDANDO_CONFIRMACAO
10. Cliente confirma:    PUT /pedidos/{id}/confirmar -> CONFIRMADO
11. Kafka: pedido.criado -> pagamento-service
12. pagamento-service chama procpag (Resilience4j)
    - OK:    pagamento.aprovado -> pedido atualiza para PAGO
    - FALHA: pagamento.pendente -> pedido marca PENDENTE_PAGAMENTO
13. Worker reprocessa pendentes quando procpag volta
```

### Maquina de Estados do Pedido

```
AGUARDANDO_CONFIRMACAO --> CONFIRMADO --> PAGO
                                     \-> PENDENTE_PAGAMENTO --> PAGO
```

---

## Eventos Kafka

| Topic | Producer | Consumer | Descricao |
|---|---|---|---|
| `pedido.criado` | pedido-service | pagamento-service | Pedido confirmado, processar pagamento |
| `pagamento.aprovado` | pagamento-service | pedido-service | Pagamento OK, atualizar pedido para PAGO |
| `pagamento.pendente` | pagamento-service | pedido-service + worker | Falha, reprocessar depois |

---

## Resiliencia

A chamada do `pagamento-service` ao `procpag` (servico externo) usa Resilience4j:

| Mecanismo | Configuracao | Descricao |
|---|---|---|
| **Circuit Breaker** | slidingWindow=5, failureRate=50%, wait=30s | Abre circuito apos 50% de falhas |
| **Retry** | maxAttempts=3, waitDuration=2s, backoff exponencial | Tenta 3 vezes |
| **Timeout** | 5s | Timeout por chamada |
| **Fallback** | PENDENTE + Kafka | Marca pendente e envia para fila |

**Worker de reprocessamento**: `@Scheduled(fixedDelay=30000)` busca pagamentos pendentes e tenta novamente.

---

## Roles e Permissoes

| Role | Descricao |
|---|---|
| **TI** | Administrador geral do sistema |
| **DONO_RESTAURANTE** | Gerencia SEU restaurante, produtos e funcionarios |
| **FUNCIONARIO** | Opera pedidos do restaurante. Nao cria/exclui produtos |
| **CLIENTE** | Consulta cardapios, cria e acompanha pedidos |

---

## ADRs - Architecture Decision Records

Decisoes arquiteturais documentadas em [`docs/adr/`](docs/adr/):

| ADR | Titulo | Status |
|---|---|---|
| 001 | [Arquitetura Hexagonal](docs/adr/ADR-001-hexagonal-architecture.md) | Aceito |
| 002 | [Kafka para Comunicacao Assincrona](docs/adr/ADR-002-kafka-async-communication.md) | Aceito |
| 003 | [Resilience4j para Resiliencia](docs/adr/ADR-003-resilience4j.md) | Aceito |
| 004 | [JWT para Autenticacao](docs/adr/ADR-004-jwt-authentication.md) | Aceito |
| 005 | [UUID v7 para Identificadores](docs/adr/ADR-005-uuid-v7.md) | Aceito |

---

## Equipe

| Nome | Contato |
|---|---|
| Danilo Fernando | danilo.bossanova@hotmail.com |

---

> Projeto desenvolvido como parte do **Tech Challenge Fase 3** da pos-graduacao em **Arquitetura de Software com Java** pela **FIAP**.
