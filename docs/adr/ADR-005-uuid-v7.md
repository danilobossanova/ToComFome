# ADR-005: UUID v7 para Identificadores

| Campo   | Valor                |
|---------|----------------------|
| Status  | Aceito               |
| Data    | 2026-04-05           |
| Autor   | Danilo Fernando      |

## Contexto

Em um sistema de microsservicos, a geracao de identificadores unicos apresenta desafios:

1. **Auto-increment**: Cada banco de dados gera IDs sequenciais independentes, causando colisoes entre servicos
2. **Coordenacao centralizada**: Um servico central de IDs seria um ponto unico de falha
3. **UUID v4 (aleatorio)**: Sem ordenacao temporal, fragmentacao de indices em bancos de dados relacionais
4. **Performance de indice**: IDs aleatorios causam page splits frequentes em indices B-Tree

Precisamos de identificadores que sejam:
- Globalmente unicos sem coordenacao
- Ordenaveis por tempo de criacao
- Eficientes para indices de banco de dados
- Geraveis localmente em cada servico

### Alternativas Consideradas

| Criterio                        | UUID v7             | UUID v4             | Auto-increment      | Snowflake ID        |
|---------------------------------|---------------------|---------------------|---------------------|---------------------|
| Unicidade global                | Sim                 | Sim                 | Nao                 | Sim                 |
| Ordenavel por tempo             | Sim                 | Nao                 | Sim (local)         | Sim                 |
| Geracao sem coordenacao         | Sim                 | Sim                 | Nao                 | Parcial (machine ID)|
| Performance de indice (B-Tree)  | Alta                | Baixa               | Alta                | Alta                |
| Previsibilidade                 | Baixa               | Baixa               | Alta (sequencial)   | Media               |
| Padrao (RFC)                    | RFC 9562            | RFC 4122            | N/A                 | Proprietario        |
| Suporte em Java                 | Java 21+ nativo     | Nativo              | JPA @GeneratedValue | Biblioteca externa  |
| Tamanho                         | 128 bits            | 128 bits            | 64 bits             | 64 bits             |

## Decisao

Adotamos **UUID v7** (RFC 9562) como padrao para todos os identificadores do sistema.

### Estrutura do UUID v7

```
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|                         unix_ts_ms (48 bits)                  |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|  ver  |       rand_a (12 bits)        |var|   rand_b (62 bits)|
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
```

- **48 bits**: Timestamp Unix em milissegundos (ordenavel)
- **4 bits**: Versao (0111 = v7)
- **12 bits**: Aleatorio (sub-milissegundo)
- **2 bits**: Variante
- **62 bits**: Aleatorio

### Exemplo de Uso

```java
// Geracao em Java 21+
UUID id = UUID.randomUUID(); // Substituir por gerador v7

// Ou usando biblioteca (ex: java-uuid-generator)
UUID id = Generators.timeBasedReorderedGenerator().generate();
```

### Regras de Aplicacao

1. **Todos os IDs de entidades** usam UUID v7 (usuarios, restaurantes, pedidos, pagamentos, itens)
2. **Nunca usar** `@GeneratedValue(strategy = GenerationType.IDENTITY)` ou `AUTO_INCREMENT`
3. **ID gerado na camada domain**, nao no banco de dados
4. **Tipo no banco**: `UUID` (PostgreSQL suporta nativamente)
5. **Tipo no Java**: `java.util.UUID`

## Consequencias

### Positivas

- **Unicidade global**: Sem risco de colisao entre microsservicos, mesmo sem coordenacao
- **Ordenacao temporal**: Registros criados em sequencia sao naturalmente ordenados, evitando page splits em indices B-Tree
- **Performance de indice**: Insercoes em ordem temporal reduzem fragmentacao no PostgreSQL
- **Seguranca**: IDs nao sao previsiveis (diferente de auto-increment), impedindo enumeracao
- **Independencia**: Cada servico gera seus proprios IDs sem depender de outro servico
- **Portabilidade**: Padrao RFC 9562, suportado por multiplas linguagens e bancos de dados

### Negativas

- **Tamanho**: 128 bits vs 64 bits de auto-increment (impacto minimo com PostgreSQL nativo)
- **Legibilidade**: UUIDs sao menos legiveveis para humanos do que IDs sequenciais
- **Overhead minimo**: Geracao envolve leitura de timestamp + aleatorio (impacto desprezivel)
- **Biblioteca adicional**: Java 21 nao possui gerador UUID v7 nativo, necessitando biblioteca como `java-uuid-generator`
