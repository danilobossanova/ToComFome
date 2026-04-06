# CLAUDE.md - Contexto do Projeto para Claude Code

## Visao Geral do Projeto

**Restaurant Online Ordering System** - Tech Challenge Fase 3 da FIAP PosTech.
Sistema de pedidos online para restaurantes, baseado em arquitetura de microsservicos.

## Arquitetura

- **Padrao**: Hexagonal (Ports & Adapters) com DDD Tactical Patterns
- **Comunicacao sincrona**: REST via API Gateway
- **Comunicacao assincrona**: Apache Kafka
- **Resiliencia**: Resilience4j (Circuit Breaker, Retry, Timeout, Fallback)

## Stack Tecnologica

| Tecnologia       | Versao / Detalhes          |
|------------------|----------------------------|
| Java             | 21 (LTS)                   |
| Spring Boot      | 3.3.x                      |
| PostgreSQL       | 16                         |
| Apache Kafka     | Via Docker                  |
| Resilience4j     | Circuit Breaker, Retry      |
| JWT              | Autenticacao entre servicos |
| UUID             | v7 para todos os IDs        |
| Docker Compose   | Orquestracao local          |
| JaCoCo           | Cobertura >= 80%            |
| Maven            | Build tool                  |

## Microsservicos

| Servico              | Porta | Descricao                                    |
|----------------------|-------|----------------------------------------------|
| api-gateway          | 8080  | Gateway central, roteamento e autenticacao   |
| auth-service         | 8081  | Autenticacao, registro, gestao de usuarios   |
| restaurante-service  | 8082  | CRUD de restaurantes, cardapios, horarios    |
| pedido-service       | 8083  | Gestao de pedidos, status, historico         |
| pagamento-service    | 8084  | Processamento de pagamentos, integracao      |
| procpag (externo)    | 8089  | Servico externo de processamento de pagamento|

## Estrutura de Pacotes (por microsservico)

```
src/main/java/br/com/fiap/postech/<servico>/
  domain/
    entity/              # Entidades de dominio (agregados, entidades)
    valueobject/         # Value Objects
  application/
    port/
      in/                # Portas de entrada (interfaces de use case)
      out/               # Portas de saida (interfaces de repositorio, mensageria)
    usecase/             # Implementacoes dos use cases
    dto/                 # DTOs de request/response
  adapter/
    in/
      web/               # Controllers REST (entrada HTTP)
      messaging/         # Consumers Kafka (entrada mensageria)
    out/
      persistence/       # Repositorios JPA, entidades JPA, mappers
      messaging/         # Producers Kafka (saida mensageria)
      http/              # Clients HTTP para outros servicos
    config/              # Configuracoes Spring, Beans, Security
```

## Regra de Ouro - Dependencias entre Camadas

**Domain e Application NUNCA importam classes do Spring, JPA ou Kafka.**

- `domain/` -> Zero dependencias externas (pure Java)
- `application/` -> Depende apenas de `domain/` e interfaces (ports)
- `adapter/` -> Implementa ports, usa Spring, JPA, Kafka, etc.

Fluxo de dependencia: `adapter -> application -> domain`

## Regras de Codificacao

### Convencoes Gerais
- **Commits**: Conventional Commits (feat:, fix:, refactor:, docs:, test:, chore:)
- **JavaDoc**: Assinado por `@author Danilo Fernando`
- **Principios**: DRY, KISS, YAGNI
- **Object Calisthenics**: Aplicar quando possivel
- **Cobertura de testes**: JaCoCo >= 80%
- **Idioma do codigo**: Classes, metodos e variaveis em portugues quando fizer sentido no dominio

### IDs
- **Todos os IDs usam UUID v7** (ordenavel por tempo, ideal para sistemas distribuidos)
- Nunca usar auto-increment

### Roles do Sistema
- `TI` - Administrador do sistema
- `DONO_RESTAURANTE` - Proprietario do restaurante
- `FUNCIONARIO` - Funcionario do restaurante
- `CLIENTE` - Cliente que faz pedidos

### Validacao
- **Bean Validation (`@Valid`, `@NotBlank`, etc.)**: Somente em DTOs na camada adapter
- **Dominio**: Valida via metodos de negocio (ex: `validar()`, construtor, factory methods)
- Nunca usar anotacoes Bean Validation em entidades de dominio

### Persistencia
- **Soft delete**: Campo `ativo` (boolean, default true). Nunca deletar fisicamente
- **Campos de auditoria**: `createdAt` (LocalDateTime), `updatedAt` (LocalDateTime)
- Entidades JPA ficam em `adapter/out/persistence/`, nunca em `domain/`

### Kafka Topics
- `pedido.criado` - Emitido quando um novo pedido e criado
- `pagamento.aprovado` - Emitido quando o pagamento e aprovado
- `pagamento.pendente` - Emitido quando o pagamento fica pendente (fallback)

### Resiliencia (Resilience4j)
- Circuit Breaker no pagamento-service ao chamar procpag
- Retry com backoff exponencial
- Timeout configuravel
- Fallback: status `PENDENTE_PAGAMENTO` + publica no topic `pagamento.pendente`

## Git - Configuracao de Autor

**NUNCA fazer commit como Claude.** Sempre como:
```
git config user.name "Danilo Fernando"
git config user.email "danilo.bossanova@hotmail.com"
```

## Comandos Uteis

```bash
# Subir infraestrutura
docker compose up -d

# Build de um servico
cd <servico> && mvn clean package -DskipTests

# Rodar testes com cobertura
cd <servico> && mvn clean verify

# Ver relatorio JaCoCo
open <servico>/target/site/jacoco/index.html
```

## ADRs (Architecture Decision Records)

Documentacao de decisoes arquiteturais em `docs/adr/`:
- ADR-001: Hexagonal Architecture
- ADR-002: Kafka Async Communication
- ADR-003: Resilience4j
- ADR-004: JWT Authentication
- ADR-005: UUID v7
