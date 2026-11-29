# 06 - Decisões de Arquitetura (ADRs resumidos)

Um **ADR** registra *o que* foi decidido, *por quê* e *o que se perde* com a escolha. Em empresas, isso evita discussões repetidas.

## ADR-01 Monólito em camadas em vez de microsserviços
- **Contexto:** equipe pequena, domínio pequeno, projeto didático.
- **Decisão:** uma aplicação, organizada em camadas.
- **Consequência:** simples de rodar, depurar e testar. Se um módulo precisar escalar sozinho, extrai-se depois. *Microsserviços resolvem problemas de organização de times grandes, e trazem custo de rede, observabilidade e consistência.*

## ADR-02 Java 21 (LTS)
- **Decisão:** usar a LTS com recursos modernos (records, sealed, pattern matching, virtual threads).
- **Consequência:** código mais curto e seguro. Exige JDK 21+.

## ADR-03 Spring Boot
- **Decisão:** framework mais usado em Java corporativo.
- **Consequência:** muita produtividade e vagas; custo: "mágica" das anotações exige estudo (ver apostila 07).

## ADR-04 JWT stateless
- **Decisão:** token assinado em vez de sessão no servidor.
- **Consequência:** escala sem estado compartilhado. Custo: revogar token antes de expirar é difícil (mitigação: expiração curta + refresh token, backlog).

## ADR-05 Flyway em vez de `ddl-auto=update`
- **Decisão:** schema por migrations SQL; Hibernate só `validate`.
- **Consequência:** mudanças de banco são revisáveis, repetíveis e auditáveis. Custo: escrever SQL.

## ADR-06 DTOs como records; entidades nunca saem da API
- **Consequência:** a API evolui sem acoplar ao banco; evita expor campos sensíveis (`senhaHash`) e `LazyInitializationException`.

## ADR-07 H2 para dev/teste e PostgreSQL para produção
- **Consequência:** feedback rápido. Risco: diferenças sutis de SQL; mitigado usando `MODE=PostgreSQL` e SQL padrão. Evolução recomendada: Testcontainers.

## ADR-08 Angular com standalone components, signals e lazy loading
- **Consequência:** menos boilerplate (sem NgModules), bundle inicial menor.

## ADR-09 Repositórios e controllers agrupados em poucos arquivos
- **Contexto:** facilitar a leitura de quem está começando (ver tudo de uma camada junto).
- **Consequência:** didático; em projeto real, um arquivo por tipo é o padrão. Exige `considerNestedRepositories = true`.

## ADR-10 Relatórios em Markdown
- **Decisão:** gerar `.md` pela API e documentar em `docs/relatorios`.
- **Consequência:** legível por humanos, versionável no Git, renderiza no GitHub.
