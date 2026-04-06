# ADR-002: Apache Kafka para Comunicacao Assincrona

| Campo   | Valor                |
|---------|----------------------|
| Status  | Aceito               |
| Data    | 2026-04-05           |
| Autor   | Danilo Fernando      |

## Contexto

O sistema de pedidos online possui fluxos que envolvem multiplos microsservicos (pedido-service, pagamento-service, restaurante-service). Alguns desses fluxos sao naturalmente assincronos:

1. Quando um pedido e criado, o pagamento-service precisa ser notificado para iniciar o processamento
2. Quando o pagamento e aprovado ou fica pendente, o pedido-service precisa atualizar o status do pedido
3. Comunicacao sincrona (REST) entre servicos cria acoplamento temporal: se o pagamento-service estiver fora do ar, o pedido-service tambem falha

Precisamos de um mecanismo de comunicacao assincrona que:
- Desacople temporalmente os servicos
- Garanta entrega das mensagens mesmo em caso de falha temporaria
- Suporte alto throughput para cenarios de pico
- Permita reprocessamento de mensagens (replay)

### Alternativas Consideradas

| Criterio                   | Apache Kafka       | RabbitMQ           | AWS SQS/SNS        |
|----------------------------|--------------------|--------------------|---------------------|
| Throughput                 | Muito alto         | Alto               | Alto                |
| Durabilidade               | Alta (log append)  | Media              | Alta                |
| Replay de mensagens        | Sim                | Nao (por padrao)   | Nao                 |
| Ordenacao                  | Por particao       | Nao garantida      | FIFO opcional       |
| Complexidade operacional   | Alta               | Media              | Baixa (gerenciado)  |
| Ecossistema Spring Boot    | Excelente          | Excelente          | Bom                 |
| Custo (local/Docker)       | Gratuito           | Gratuito           | Pago                |
| Event Sourcing ready       | Sim                | Nao                | Nao                 |

## Decisao

Adotamos **Apache Kafka** como broker de mensageria para comunicacao assincrona entre microsservicos.

### Topics Definidos

| Topic                  | Producer             | Consumer             | Descricao                                    |
|------------------------|----------------------|----------------------|----------------------------------------------|
| `pedido.criado`        | pedido-service       | pagamento-service    | Notifica criacao de novo pedido               |
| `pagamento.aprovado`   | pagamento-service    | pedido-service       | Notifica aprovacao do pagamento               |
| `pagamento.pendente`   | pagamento-service    | pedido-service       | Notifica pagamento pendente (fallback)        |

### Fluxo Principal

```
[Cliente] -> POST /pedidos -> [pedido-service]
                                    |
                                    v
                          Kafka: pedido.criado
                                    |
                                    v
                          [pagamento-service]
                                    |
                          Chama procpag (externo)
                                    |
                        +-----------+-----------+
                        |                       |
                   Sucesso                   Falha
                        |                       |
              Kafka: pagamento.aprovado   Kafka: pagamento.pendente
                        |                       |
                        v                       v
                   [pedido-service]        [pedido-service]
                   Status: PAGO           Status: PENDENTE_PAGAMENTO
```

### Configuracao

- **Consumer Group**: Um por microsservico (ex: `pedido-service-group`, `pagamento-service-group`)
- **Serializacao**: JSON (JsonSerializer / JsonDeserializer do Spring Kafka)
- **Retry**: Configurado via Spring Kafka retry template com backoff
- **Dead Letter Topic**: Para mensagens que falharem apos todas as tentativas

## Consequencias

### Positivas

- **Desacoplamento temporal**: Servicos nao precisam estar disponiveis simultaneamente
- **Resiliencia**: Mensagens sao persistidas no Kafka e podem ser reprocessadas
- **Escalabilidade**: Kafka suporta alto throughput com particoes
- **Rastreabilidade**: Log de eventos imutavel facilita auditoria e debug
- **Replay**: Possibilidade de reprocessar eventos historicos

### Negativas

- **Complexidade operacional**: Kafka requer Zookeeper/KRaft, configuracao de topics e monitoramento
- **Eventual consistency**: O sistema opera com consistencia eventual, exigindo tratamento adequado
- **Overhead para desenvolvimento local**: Necessidade de Docker Compose para subir o Kafka
- **Depuracao mais complexa**: Fluxos assincronos sao mais dificeis de rastrear do que chamadas REST
