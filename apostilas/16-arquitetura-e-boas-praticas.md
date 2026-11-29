# 16 - Arquitetura e Boas Práticas

**Objetivo:** pensar além do código: organizar, evoluir e manter sistemas.

## 1. Clean code (essencial)

- **Nomes que revelam intenção**: `calcularPercentual`, não `calc2`.
- **Funções pequenas**, uma coisa só.
- **Sem números/strings mágicos**: use constantes ou enums.
- **Comentário explica o porquê**, não o quê.
- **DRY** (não repita), **KISS** (mantenha simples), **YAGNI** (não construa o que não precisa ainda).
- **Falhe cedo**: valide na entrada e lance exceções claras.
- **Refatore** continuamente, com testes como rede de segurança.

## 2. Arquitetura em camadas (usada no projeto)

`web → service → domain / repository`. Vantagens: simples, conhecida de todos. Risco: "modelo anêmico" (entidades sem comportamento, toda regra no serviço). **Neste projeto** as regras vivem nas entidades (`Trilha.publicar`, `ProgressoTopico.atualizar`) - isso é *modelo rico*.

## 3. Outras arquiteturas (para você reconhecer)

| Arquitetura | Ideia | Quando |
|---|---|---|
| **Hexagonal / Ports & Adapters** | Domínio no centro; tecnologias (web, banco) são plugins | Domínio complexo, longa vida |
| **Clean Architecture** | Dependências apontam para dentro | Idem |
| **Modular Monolith** | Monólito dividido em módulos isolados | Passo intermediário antes de microsserviços |
| **Microsserviços** | Serviços pequenos e independentes | Times grandes, escala diferenciada |
| **Event-driven** | Serviços reagem a eventos (Kafka/RabbitMQ) | Desacoplamento, integrações |
| **CQRS** | Separa leitura de escrita | Leitura e escrita com necessidades muito distintas |

> Regra de ouro: **comece simples**. Microsserviços trocam complexidade de código por complexidade de operação (rede, tolerância a falhas, consistência eventual).

## 4. DDD em 1 página (Domain-Driven Design)

- **Linguagem ubíqua**: devs e negócio usam os mesmos termos (Trilha, Matrícula...).
- **Entidade** (identidade), **Objeto de valor** (sem identidade, imutável), **Agregado** (grupo consistente com uma raiz: `Trilha` é raiz dos `Topico`), **Repositório**, **Serviço de domínio**, **Evento de domínio** (`TrilhaConcluida`).
- **Bounded context**: fronteira onde um modelo vale (ex.: "Aluno" em Matrículas ≠ "Aluno" em Financeiro).

## 5. Padrões de projeto (GoF) que você já usou sem notar

| Padrão | Onde |
|---|---|
| **Factory/Builder** | `JwtClaimsSet.builder()` |
| **Strategy** | `PasswordEncoder` (algoritmo trocável) |
| **Observer** | eventos (`@EventListener`) |
| **Singleton** | beans do Spring |
| **Repository** | `*Repository` |
| **DTO / Mapper** | `TrilhaResponse.de(...)` |
| **Proxy** | `@Transactional`, segurança por método |
| **Template Method** | filtros do Spring Security |

## 6. API design

- Contratos estáveis; mudanças *aditivas* não quebram clientes.
- Erros consistentes e úteis.
- Idempotência onde cabe (PUT/DELETE).
- Paginação, filtros, ordenação.
- Documentação viva (OpenAPI).

## 7. Concorrência e consistência

- Duas requisições simultâneas podem violar uma regra checada em código ("já existe matrícula?" → ambas dizem "não"). **Constraint única no banco** é a garantia final (`uk_matricula`).
- **Lock otimista** (`@Version` na entidade) para edições concorrentes.
- Operações com efeitos externos (e-mail) após o *commit* (`@TransactionalEventListener`).

## 8. Performance (em ordem de ataque)

1. **Meça** antes de otimizar (profiling, métricas).
2. Consultas: índices, evitar N+1, paginar, projeções.
3. Cache (Caffeine/Redis) para leituras frequentes e pouco mutáveis.
4. Conexões: pool (HikariCP) dimensionado.
5. Só então: concorrência, virtual threads, mensageria.

## 9. Trade-offs: nada é de graça

Cada decisão ganha algo e perde algo. Registre em ADRs (`docs/06-decisoes.md`). Seniores se distinguem por **explicar trade-offs**, não por saber a "melhor" ferramenta.

## 10. Revisão de código

- Pequenos PRs (< 400 linhas).
- Revise lógica, testes, legibilidade e segurança; não gosto pessoal.
- Seja gentil e específico: "e se `total` for 0?" ajuda mais que "isso está errado".

## 11. Exercícios

1. Liste 3 trechos do projeto que você refatoraria e justifique.
2. Desenhe o diagrama de classes do domínio.
3. Identifique agregados e raízes. Por que `Matricula` não é parte de `Trilha`?
4. Adicione `@Version` em `ProgressoTopico` e simule edição concorrente em teste.
5. Escreva um ADR para "adicionar cache de trilhas".
6. Esboce como separar em módulos (Catálogo, Matrículas, Relatórios) sem microsserviços.

## Checklist

- [ ] Sei explicar camadas, SOLID e DDD básico
- [ ] Reconheço padrões de projeto no código
- [ ] Escrevi um ADR
