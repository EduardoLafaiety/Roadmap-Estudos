# 02 - Arquitetura

## 1. Visão geral

```
┌────────────┐   HTTP/JSON    ┌──────────────┐   JDBC    ┌────────────┐
│  Navegador │ ─────────────► │  Spring Boot │ ────────► │ PostgreSQL │
│  (Angular) │ ◄───────────── │   (Java 21)  │ ◄──────── │   (dados)  │
└────────────┘   JWT no header└──────────────┘           └────────────┘
      ▲                              │
      │ em produção, um nginx serve  └─ Flyway cria/versiona as tabelas
      └─ os arquivos do Angular e repassa /api para o backend
```

É um **monólito modular em camadas**: uma só aplicação backend, organizada em camadas com responsabilidades claras. Para um sistema deste tamanho, microsserviços seriam complexidade sem benefício (ver `06-decisoes.md`).

## 2. Camadas do backend

```
web          ->  Controllers + DTOs        (traduz HTTP; valida entrada)
service      ->  Regras de aplicação       (orquestra, transações, eventos)
domain       ->  Entidades + regras puras  (o "coração")
repository   ->  Acesso a dados           (Spring Data JPA)
security     ->  JWT                       (emite e valida tokens)
config       ->  Beans e configuração
exception    ->  Erros de negócio e tratador global (RFC 7807)
```

**Regra de dependência:** `web → service → domain/repository`. Nunca o contrário. O domínio não conhece HTTP.

### Fluxo de uma requisição (exemplo: concluir um tópico)

1. Angular chama `PUT /api/matriculas/trilha/1/topicos/3` com `Authorization: Bearer <jwt>`.
2. O filtro de segurança valida a assinatura e expiração do JWT e monta a `Authentication`.
3. `MatriculaController` valida o corpo (`@Valid`) e extrai o id do usuário do token.
4. `MatriculaService.atualizarProgresso` (dentro de uma **transação**) aplica RN07, chama `ProgressoTopico.atualizar` (RN04/RN05) e verifica RN09.
5. O JPA grava no banco; se algo lançar exceção, a transação inteira sofre **rollback**.
6. O resultado volta como `MatriculaResponse` (record) em JSON.
7. Erros viram `ProblemDetail` pelo `TratadorDeErros`.

## 3. Modelo de dados

```
usuario 1───* matricula *───1 trilha 1───* topico
                  │                          │
                  └──1───* progresso_topico *───1
```

| Tabela | Chaves/constraints importantes |
|---|---|
| `usuario` | `email UNIQUE` |
| `topico` | `UNIQUE(trilha_id, ordem)` |
| `matricula` | `UNIQUE(usuario_id, trilha_id)` |
| `progresso_topico` | `UNIQUE(matricula_id, topico_id)` |

O schema é versionado em `backend/src/main/resources/db/migration` (Flyway). **Nunca edite uma migration já aplicada**: crie a `V3__...`.

## 4. Recursos modernos do Java usados (e onde ver)

| Recurso | Versão | Onde |
|---|---|---|
| Records | 16 | `web/dto/Dtos.java` |
| Sealed interfaces | 17 | `service/EventoDominio.java` |
| Pattern matching em `switch` + record patterns | 21 | `EventoDominio.Ouvinte`, `RelatorioService` |
| Text blocks | 15 | `RelatorioService.resumoMarkdown` |
| Streams e Collectors | 8+ | `MatriculaService.montar` |
| Virtual Threads | 21 | `spring.threads.virtual.enabled=true` |
| `Optional` | 8 | repositórios e serviços |
| `var` | 10 | em todo o código |

## 5. Segurança

- **Senhas**: BCrypt (hash lento e com *salt*). Nunca se guarda a senha em texto.
- **Autenticação**: login devolve JWT (HS256) com `sub` (id), `email`, `papel` e expiração.
- **Autorização**: `@PreAuthorize("hasRole('ADMIN')")` nos endpoints administrativos.
- **Stateless**: nenhuma sessão no servidor → escala horizontalmente e dispensa CSRF.
- **CORS**: somente a origem do frontend é permitida.
- **Erros genéricos no login**: não revelam se o e-mail existe.
- **Para produção**: trocar `JWT_SECRET`, usar HTTPS, limitar tentativas de login (rate limit), considerar refresh tokens.

## 6. Frontend (Angular)

```
core/    -> serviços e infraestrutura (auth, api, interceptor, guards, models)
pages/   -> telas (cada uma é um componente standalone com lazy loading)
```

- **Signals** guardam estado reativo (`AuthService.usuario`).
- **Interceptor** injeta o JWT em toda chamada e trata 401.
- **Guards** protegem rotas (`logadoGuard`, `adminGuard`).
- **Proxy de desenvolvimento** (`proxy.conf.json`) encaminha `/api` para `localhost:8080`, evitando CORS no dev.

## 7. Qualidade

- Testes unitários de domínio (sem Spring, milissegundos).
- Teste de integração ponta a ponta com MockMvc + H2 + Flyway real.
- CI no GitHub Actions: build/test do backend, build do frontend, build das imagens.
