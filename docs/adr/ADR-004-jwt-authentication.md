# ADR-004: JWT para Autenticacao entre Microsservicos

| Campo   | Valor                |
|---------|----------------------|
| Status  | Aceito               |
| Data    | 2026-04-05           |
| Autor   | Danilo Fernando      |

## Contexto

O sistema e composto por multiplos microsservicos que precisam autenticar e autorizar requisicoes. Os requisitos sao:

1. Autenticacao centralizada com propagacao para todos os servicos
2. Autorizacao baseada em roles (CLIENTE, DONO_RESTAURANTE, FUNCIONARIO, TI)
3. Sem necessidade de sessao server-side (stateless)
4. Performance: nao consultar banco de dados a cada requisicao para validar autenticacao
5. Compatibilidade com API Gateway para validacao centralizada

### Alternativas Consideradas

| Criterio                     | JWT                  | OAuth2 + Opaque Token | Session (Cookie)     |
|------------------------------|----------------------|-----------------------|----------------------|
| Stateless                    | Sim                  | Nao (introspection)   | Nao                  |
| Performance por requisicao   | Alta (local)         | Media (introspection) | Media (session store)|
| Propagacao entre servicos    | Simples (header)     | Complexa              | Muito complexa       |
| Revogacao imediata           | Dificil              | Facil                 | Facil                |
| Payload customizavel         | Sim (claims)         | Limitado              | Limitado             |
| Complexidade de implementacao| Baixa                | Alta                  | Media                |
| Adequacao para microsservicos| Excelente            | Boa                   | Fraca                |

## Decisao

Adotamos **JWT (JSON Web Token)** para autenticacao e autorizacao em todo o sistema.

### Fluxo de Autenticacao

```
[Cliente] -> POST /auth/login -> [auth-service]
                                      |
                                 Valida credenciais
                                      |
                                 Gera JWT (secret compartilhado)
                                      |
                                 Retorna token
                                      |
[Cliente] -> GET /restaurantes (Authorization: Bearer <JWT>) -> [api-gateway]
                                                                      |
                                                               Valida JWT
                                                               Extrai claims
                                                                      |
                                                               Propaga header
                                                                      |
                                                           [restaurante-service]
                                                               Autoriza por role
```

### Estrutura do JWT

```json
{
  "sub": "uuid-v7-do-usuario",
  "nome": "Nome do Usuario",
  "email": "usuario@email.com",
  "role": "CLIENTE",
  "iat": 1712300000,
  "exp": 1712386400
}
```

### Roles e Permissoes

| Role               | Descricao                           | Permissoes principais                          |
|--------------------|-------------------------------------|------------------------------------------------|
| `TI`               | Administrador do sistema            | Acesso total, gestao de usuarios               |
| `DONO_RESTAURANTE` | Proprietario do restaurante         | CRUD do seu restaurante, cardapio, pedidos      |
| `FUNCIONARIO`      | Funcionario do restaurante          | Visualizar e atualizar pedidos do restaurante   |
| `CLIENTE`          | Cliente que faz pedidos             | Buscar restaurantes, criar pedidos, ver status  |

### Configuracao

- **Algoritmo**: HMAC-SHA256 (HS256) com secret compartilhado entre servicos
- **Expiracao**: Configuravel (padrao: 24h)
- **Validacao**: No api-gateway (centralizada) e nos servicos individuais (defesa em profundidade)
- **Secret**: Configurado via variavel de ambiente `JWT_SECRET`

## Consequencias

### Positivas

- **Stateless**: Nenhum estado de sessao armazenado no servidor, facilitando escalabilidade horizontal
- **Performance**: Validacao local do token sem necessidade de consulta ao banco ou ao auth-service
- **Simplicidade**: Propagacao via header `Authorization: Bearer <token>` e padrao HTTP
- **Claims customizaveis**: Role, nome e email disponiveis em todos os servicos sem consulta adicional
- **Compatibilidade**: Padrao amplamente suportado por bibliotecas e frameworks

### Negativas

- **Revogacao**: Nao ha revogacao imediata de tokens (mitigacao: expiracao curta + blacklist se necessario)
- **Tamanho do payload**: JWT e maior que um session ID, impactando levemente o tamanho dos headers
- **Secret compartilhado**: Todos os servicos precisam conhecer o secret (mitigacao: variavel de ambiente segura)
- **Dados potencialmente desatualizados**: Se o role do usuario mudar, o token antigo ainda carrega o role anterior ate expirar
