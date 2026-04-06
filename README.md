# Restaurant Online Ordering System

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen?style=flat-square&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-latest-black?style=flat-square&logo=apachekafka)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

**Tech Challenge Fase 3** - FIAP PosTech Software Architecture

Sistema de pedidos online para restaurantes, construido com arquitetura de microsservicos seguindo padroes de Arquitetura Hexagonal e DDD.

---

## Sumario

- [Sobre o Projeto](#sobre-o-projeto)
- [Arquitetura](#arquitetura)
- [Microsservicos](#microsservicos)
- [Stack Tecnologica](#stack-tecnologica)
- [Pre-requisitos](#pre-requisitos)
- [Como Executar](#como-executar)
- [Endpoints da API](#endpoints-da-api)
- [Eventos Kafka](#eventos-kafka)
- [ADRs](#adrs---architecture-decision-records)
- [Equipe](#equipe)
- [Licenca](#licenca)

---

## Sobre o Projeto

O sistema permite que clientes facam pedidos em restaurantes cadastrados na plataforma. Proprietarios de restaurantes gerenciam seus estabelecimentos, cardapios e pedidos. O processamento de pagamentos e realizado de forma assincrona com estrategia de resiliencia para garantir disponibilidade.

### Funcionalidades Principais

- Cadastro e autenticacao de usuarios (clientes, donos de restaurante, funcionarios)
- Gestao de restaurantes e cardapios
- Realizacao e acompanhamento de pedidos
- Processamento de pagamentos com resiliencia (Circuit Breaker + Fallback)
- Comunicacao assincrona entre servicos via Kafka

---

## Arquitetura

O sistema utiliza **Arquitetura Hexagonal (Ports & Adapters)** combinada com **padroes taticos de DDD**, garantindo isolamento total do dominio de negocio em relacao a frameworks e infraestrutura.

```
                        +------------------+
                        |   API Gateway    |
                        |     (:8080)      |
                        +--------+---------+
                                 |
              +------------------+------------------+
              |                  |                  |
    +---------v------+  +-------v--------+  +------v---------+
    | auth-service   |  | restaurante-   |  | pedido-service |
    |   (:8081)      |  | service (:8082)|  |   (:8083)      |
    +----------------+  +----------------+  +-------+--------+
                                                    |
                                              Kafka | pedido.criado
                                                    |
                                           +--------v---------+
                                           | pagamento-service|
                                           |    (:8084)       |
                                           +--------+---------+
                                                    |
                                            +-------v--------+
                                            | procpag        |
                                            | (:8089 externo)|
                                            +----------------+
```

### Estrutura de Cada Microsservico

```
domain/           Entidades e Value Objects (zero dependencias externas)
application/      Ports (in/out), Use Cases, DTOs
adapter/          Controllers, Repositories JPA, Kafka Producers/Consumers
```

**Regra de ouro**: as camadas `domain` e `application` nunca importam classes de Spring, JPA ou Kafka.

---

## Microsservicos

| Servico               | Porta | Descricao                                              |
|-----------------------|-------|--------------------------------------------------------|
| **api-gateway**       | 8080  | Gateway central, roteamento e validacao JWT            |
| **auth-service**      | 8081  | Autenticacao, registro e gestao de usuarios            |
| **restaurante-service** | 8082 | CRUD de restaurantes, cardapios e horarios de funcionamento |
| **pedido-service**    | 8083  | Criacao, acompanhamento e historico de pedidos          |
| **pagamento-service** | 8084  | Processamento de pagamentos com resiliencia             |
| **procpag** (externo) | 8089  | Servico externo de processamento de pagamento           |

---

## Stack Tecnologica

| Categoria        | Tecnologia                        |
|------------------|-----------------------------------|
| Linguagem        | Java 21 (LTS)                     |
| Framework        | Spring Boot 3.3                   |
| Banco de Dados   | PostgreSQL 16                     |
| Mensageria       | Apache Kafka                      |
| Resiliencia      | Resilience4j                      |
| Autenticacao     | JWT (JSON Web Token)              |
| IDs              | UUID v7 (RFC 9562)                |
| Build            | Maven                             |
| Containers       | Docker + Docker Compose           |
| Testes           | JUnit 5, Mockito, JaCoCo (>= 80%)|

---

## Pre-requisitos

- [Docker](https://docs.docker.com/get-docker/) >= 24.0
- [Docker Compose](https://docs.docker.com/compose/) >= 2.20
- [Java 21](https://adoptium.net/) (para desenvolvimento local)
- [Maven](https://maven.apache.org/) >= 3.9 (para desenvolvimento local)

---

## Como Executar

### Subir todo o ambiente

```bash
docker compose up -d
```

### Verificar status dos servicos

```bash
docker compose ps
```

### Parar o ambiente

```bash
docker compose down
```

### Ver logs de um servico especifico

```bash
docker compose logs -f <nome-do-servico>
```

### Acessar documentacao do procpag (servico externo)

```
http://localhost:8089/openapi.yml
```

---

## Endpoints da API

### Auth Service (`:8081`)

| Metodo | Endpoint               | Descricao                   | Acesso       |
|--------|------------------------|-----------------------------|--------------|
| POST   | `/auth/register`       | Registrar novo usuario      | Publico      |
| POST   | `/auth/login`          | Autenticar e obter JWT      | Publico      |
| GET    | `/auth/me`             | Dados do usuario logado     | Autenticado  |
| PUT    | `/auth/password`       | Alterar senha               | Autenticado  |

### Restaurante Service (`:8082`)

| Metodo | Endpoint                              | Descricao                         | Acesso              |
|--------|---------------------------------------|-----------------------------------|---------------------|
| POST   | `/restaurantes`                       | Criar restaurante                 | DONO_RESTAURANTE    |
| GET    | `/restaurantes`                       | Listar restaurantes               | Publico             |
| GET    | `/restaurantes/{id}`                  | Buscar restaurante por ID         | Publico             |
| PUT    | `/restaurantes/{id}`                  | Atualizar restaurante             | DONO_RESTAURANTE    |
| DELETE | `/restaurantes/{id}`                  | Desativar restaurante (soft delete)| DONO_RESTAURANTE   |
| POST   | `/restaurantes/{id}/cardapio`         | Adicionar item ao cardapio        | DONO_RESTAURANTE    |
| GET    | `/restaurantes/{id}/cardapio`         | Listar cardapio                   | Publico             |

### Pedido Service (`:8083`)

| Metodo | Endpoint                  | Descricao                    | Acesso              |
|--------|---------------------------|------------------------------|---------------------|
| POST   | `/pedidos`                | Criar novo pedido            | CLIENTE             |
| GET    | `/pedidos`                | Listar pedidos do usuario    | Autenticado         |
| GET    | `/pedidos/{id}`           | Buscar pedido por ID         | Autenticado         |
| PUT    | `/pedidos/{id}/status`    | Atualizar status do pedido   | FUNCIONARIO, DONO   |

### Pagamento Service (`:8084`)

| Metodo | Endpoint                      | Descricao                    | Acesso          |
|--------|-------------------------------|------------------------------|-----------------|
| GET    | `/pagamentos/{pedidoId}`      | Consultar status do pagamento| Autenticado     |

---

## Eventos Kafka

| Topic                  | Producer            | Consumer            | Payload Principal                       |
|------------------------|---------------------|---------------------|-----------------------------------------|
| `pedido.criado`        | pedido-service      | pagamento-service   | pedidoId, clienteId, valor, itens       |
| `pagamento.aprovado`   | pagamento-service   | pedido-service      | pedidoId, pagamentoId, status           |
| `pagamento.pendente`   | pagamento-service   | pedido-service      | pedidoId, pagamentoId, motivo           |

---

## ADRs - Architecture Decision Records

Decisoes arquiteturais documentadas em [`docs/adr/`](docs/adr/):

| ADR | Titulo                                    | Status  |
|-----|-------------------------------------------|---------|
| 001 | [Arquitetura Hexagonal](docs/adr/ADR-001-hexagonal-architecture.md) | Aceito |
| 002 | [Kafka para Comunicacao Assincrona](docs/adr/ADR-002-kafka-async-communication.md) | Aceito |
| 003 | [Resilience4j para Resiliencia](docs/adr/ADR-003-resilience4j.md) | Aceito |
| 004 | [JWT para Autenticacao](docs/adr/ADR-004-jwt-authentication.md) | Aceito |
| 005 | [UUID v7 para Identificadores](docs/adr/ADR-005-uuid-v7.md) | Aceito |

---

## Equipe

| Nome             | RM       | Contato                          |
|------------------|----------|----------------------------------|
| Danilo Fernando  | -        | danilo.bossanova@hotmail.com     |

---

## Licenca

Este projeto esta licenciado sob a [MIT License](LICENSE).

---

> Projeto desenvolvido como parte do **Tech Challenge Fase 3** da pos-graduacao em **Software Architecture** pela **FIAP**.
