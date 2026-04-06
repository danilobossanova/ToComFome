# ADR-001: Arquitetura Hexagonal (Ports & Adapters)

| Campo   | Valor                |
|---------|----------------------|
| Status  | Aceito               |
| Data    | 2026-04-05           |
| Autor   | Danilo Fernando      |

## Contexto

O Tech Challenge Fase 3 exige a construcao de um sistema de pedidos online para restaurantes utilizando microsservicos. Precisamos de uma arquitetura que:

1. Isole o dominio de negocio das dependencias externas (frameworks, bancos de dados, mensageria)
2. Facilite a testabilidade das regras de negocio sem necessidade de infraestrutura
3. Permita trocar adaptadores (ex: de PostgreSQL para MongoDB, de Kafka para RabbitMQ) sem impactar o dominio
4. Seja compativel com padroes taticos de DDD (Entities, Value Objects, Aggregates)

### Alternativas Consideradas

| Criterio                          | Hexagonal (Ports & Adapters) | Clean Architecture | Spring Boot Way (MVC) |
|-----------------------------------|------------------------------|--------------------|-----------------------|
| Isolamento do dominio             | Alto                         | Alto               | Baixo                 |
| Complexidade de implementacao     | Media                        | Alta               | Baixa                 |
| Testabilidade do dominio          | Alta                         | Alta               | Media                 |
| Curva de aprendizado              | Media                        | Alta               | Baixa                 |
| Compatibilidade com DDD           | Excelente                    | Excelente          | Fraca                 |
| Numero de camadas                 | 3 (domain, application, adapter) | 4+ (entities, use cases, interface adapters, frameworks) | 3 (controller, service, repository) |
| Flexibilidade para trocar infra   | Alta                         | Alta               | Baixa                 |
| Adequacao para microsservicos     | Alta                         | Alta               | Media                 |
| Overhead de boilerplate           | Moderado                     | Alto               | Baixo                 |

### Por que NAO Clean Architecture?

Embora a Clean Architecture oferea isolamento equivalente, ela introduz camadas adicionais (Interface Adapters, Frameworks & Drivers) que aumentam a complexidade sem beneficio proporcional para o escopo deste projeto. A Hexagonal e mais pragmatica: define claramente Ports (interfaces) e Adapters (implementacoes) sem exigir tantas camadas intermediarias.

### Por que NAO Spring Boot Way (MVC)?

O padrao MVC do Spring Boot acopla fortemente o dominio ao framework (anotacoes JPA nas entidades, Spring Data nos repositorios). Isso dificulta a testabilidade pura do dominio e impede a troca de infraestrutura sem reescrever regras de negocio.

## Decisao

Adotamos **Arquitetura Hexagonal (Ports & Adapters) com Padroes Taticos de DDD**.

### Estrutura de Camadas

```
adapter/  ->  application/  ->  domain/
(infra)       (use cases)       (regras de negocio)
```

- **domain/**: Entidades, Value Objects. Zero dependencias externas.
- **application/**: Ports (interfaces in/out), Use Cases, DTOs.
- **adapter/**: Controllers, Repositories JPA, Producers/Consumers Kafka, configuracoes Spring.

### Regra Fundamental

As camadas `domain` e `application` **NUNCA** importam classes de frameworks externos (Spring, JPA, Kafka, Jackson). Toda dependencia externa e abstraida por Ports (interfaces) e implementada em Adapters.

## Consequencias

### Positivas

- **Testabilidade**: Regras de negocio podem ser testadas com testes unitarios puros, sem Spring Context
- **Flexibilidade**: Adaptadores podem ser trocados sem impactar o dominio (ex: trocar banco de dados)
- **Clareza de responsabilidades**: Cada camada tem um papel bem definido
- **Compatibilidade com DDD**: Padroes taticos (Entity, Value Object, Aggregate) encaixam naturalmente na camada domain
- **Independencia de framework**: O core da aplicacao nao depende do Spring Boot

### Negativas

- **Mais boilerplate**: Mappers entre entidades de dominio e entidades JPA, DTOs de entrada/saida
- **Curva de aprendizado**: Desenvolvedores acostumados com Spring MVC precisam adaptar-se
- **Mais interfaces**: Cada port (in/out) requer uma interface e pelo menos uma implementacao
