# ADR-003: Resilience4j para Resiliencia de Microsservicos

| Campo   | Valor                |
|---------|----------------------|
| Status  | Aceito               |
| Data    | 2026-04-05           |
| Autor   | Danilo Fernando      |

## Contexto

O pagamento-service depende de um servico externo (procpag, porta 8089) para processar pagamentos. Esse servico externo pode:

1. Ficar indisponivel temporariamente
2. Responder com alta latencia
3. Retornar erros intermitentes (500, timeout)

Sem um mecanismo de resiliencia, qualquer falha no procpag se propagaria em cascata para o pedido-service e, consequentemente, para o cliente. Precisamos de:

- **Circuit Breaker**: Interromper chamadas a um servico instavel para evitar sobrecarga
- **Retry**: Retentar chamadas que falharam por erros transitorios
- **Timeout**: Limitar o tempo de espera por resposta
- **Fallback**: Oferecer uma resposta alternativa quando o servico externo falhar

### Alternativas Consideradas

| Criterio                    | Resilience4j        | Spring Cloud Circuit Breaker | Hystrix (Netflix)   |
|-----------------------------|---------------------|------------------------------|---------------------|
| Manutencao ativa            | Sim                 | Sim (wrapper)                | Nao (deprecated)    |
| Integracao Spring Boot      | Nativa              | Abstrata                     | Legacy              |
| Peso (dependencias)         | Leve                | Medio                        | Pesado              |
| Programacao funcional       | Sim                 | Parcial                      | Nao                 |
| Metricas (Prometheus, etc.) | Nativo              | Via adapter                  | Limitado            |
| Configuracao declarativa    | Sim (YAML/props)    | Sim                          | Anotacoes           |
| Composicao de patterns      | Excelente           | Limitada                     | Limitada            |

## Decisao

Adotamos **Resilience4j** como biblioteca de resiliencia para proteger chamadas a servicos externos, especificamente no pagamento-service ao comunicar-se com o procpag.

### Patterns Implementados

#### 1. Circuit Breaker

```yaml
resilience4j.circuitbreaker:
  instances:
    procpag:
      slidingWindowSize: 10
      failureRateThreshold: 50
      waitDurationInOpenState: 30s
      permittedNumberOfCallsInHalfOpenState: 3
```

- **Fechado** (CLOSED): Todas as requisicoes passam normalmente
- **Aberto** (OPEN): Requisicoes sao bloqueadas, fallback e acionado
- **Semi-aberto** (HALF_OPEN): Algumas requisicoes sao permitidas para testar a recuperacao

#### 2. Retry

```yaml
resilience4j.retry:
  instances:
    procpag:
      maxAttempts: 3
      waitDuration: 1s
      exponentialBackoffMultiplier: 2
      retryExceptions:
        - java.io.IOException
        - java.util.concurrent.TimeoutException
```

#### 3. Timeout

```yaml
resilience4j.timelimiter:
  instances:
    procpag:
      timeoutDuration: 5s
```

### Estrategia de Fallback

Quando todas as tentativas falham e o Circuit Breaker abre, o pagamento-service executa o fallback:

1. Marca o pagamento com status `PENDENTE_PAGAMENTO`
2. Publica mensagem no Kafka topic `pagamento.pendente`
3. O pedido-service consome a mensagem e atualiza o status do pedido
4. O cliente e informado que o pagamento esta sendo processado
5. Um mecanismo de retry (scheduler ou consumer) pode reprocessar pagamentos pendentes posteriormente

```
[pagamento-service] -> Chamada procpag
                           |
                     Falha (Circuit Breaker OPEN)
                           |
                     Fallback:
                       - Status = PENDENTE_PAGAMENTO
                       - Kafka: pagamento.pendente
                           |
                     [pedido-service]
                       - Atualiza pedido
                       - Notifica cliente
```

## Consequencias

### Positivas

- **Protecao contra cascata de falhas**: Circuit Breaker impede que falhas no procpag derrubem todo o sistema
- **Experiencia do usuario**: Cliente recebe resposta mesmo quando o servico de pagamento esta indisponivel
- **Auto-recuperacao**: Circuit Breaker automaticamente testa e reestabelece conexao quando o servico volta
- **Observabilidade**: Resilience4j expoe metricas nativamente para monitoramento
- **Retry inteligente**: Backoff exponencial evita sobrecarga do servico em recuperacao

### Negativas

- **Complexidade adicional**: Configuracao de thresholds requer tuning e testes de carga
- **Consistencia eventual**: Pagamentos pendentes precisam de mecanismo de reconciliacao
- **Mais cenarios de teste**: Necessario testar todos os estados do Circuit Breaker (closed, open, half-open)
- **Latencia no retry**: Retries adicionam latencia em cenarios de falha
