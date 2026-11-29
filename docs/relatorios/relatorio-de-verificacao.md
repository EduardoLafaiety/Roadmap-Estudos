# Relatório de Verificação (29/11/2026)

Registro do que foi executado de fato ao montar o projeto.

## Ambiente

| Item | Versão |
|---|---|
| JDK | 25 (compilando com `--release 21`) |
| Maven (wrapper) | 3.9.11 |
| Spring Boot | 3.5.7 |
| Node / npm | 24 / 11 |
| Angular CLI | 22 |

## Resultados

| Verificação | Resultado |
|---|---|
| `mvnw test` (backend) | **5 testes, 0 falhas** |
| `ng build` (frontend, produção) | **Sucesso** (bundle inicial ~74 kB transferidos, 5 chunks lazy) |
| `docker compose config` | Válido |
| Backend executado como JAR | Subiu em poucos segundos; `/actuator/health` = `UP` |
| Fluxo manual via API (registro → matrícula → progresso → relatórios) | Conforme esperado |

## Comportamento observado na API real

| Cenário | Esperado | Obtido |
|---|---|---|
| Concluir tópico 2 sem concluir o 1 (RN07) | Rejeitar | Rejeitado (422) |
| Concluir tópicos 1-3 de 5 | 60% | 60% |
| Aluno acessando `/api/relatorios/resumo` | 403 | 403 |
| Relatório geral e pessoal em `.md` | Gerados | Ver `exemplo-relatorio-geral.md` e `exemplo-meu-progresso.md` |

## Teste da interface no navegador (`npm start` + JAR do backend)

| Passo | Resultado |
|---|---|
| Lista de trilhas via proxy `/api` | 3 trilhas exibidas, sem erros no console |
| Cadastro de aluno pela tela | OK; sessão persistida (menu mostra o nome) |
| Matrícula na trilha 1 | OK; redireciona para "Meu progresso" |
| Iniciar tópico 3 sem concluir o 2 | Mensagem da RN07 exibida na tela |
| Iniciar e concluir tópico 1 | Barra de progresso em 20% |
| "Ver meu relatório (.md)" | Relatório Markdown exibido |

Não foram testados: tela de admin e logout/expiração de token.

## `docker compose up --build` (executado)

| Verificação | Resultado |
|---|---|
| Build das imagens `backend` (multi-stage) e `frontend` (Node → nginx) | Sucesso |
| Containers | `db` healthy; `backend` e `frontend` Up |
| Backend com perfil `prod` | Flyway aplicou V1 e V2 no PostgreSQL 17; Tomcat na 8080 |
| `GET /actuator/health` | `UP` |
| `GET http://localhost:4200/api/trilhas` (nginx → backend) | 3 trilhas |
| `POST /api/auth/registro` via nginx | OK; usuário gravado no Postgres (`psql` confirmou) |
| Admin criado por `ADMIN_SENHA` | Presente na tabela `usuario` |

Não foi repetido o teste da interface no navegador sobre a versão em Docker.

## O que NÃO foi verificado

- Pipeline do GitHub Actions (não executado, pois o repositório ainda não está no GitHub).
- Testes unitários do frontend (o scaffold foi criado com `--skip-tests`).

## Pendências conhecidas / dívida técnica

- Sem rate limit no login.
- Sem refresh token (token vale 120 min).
- Sem tela de administração para criar trilhas (os endpoints existem).
- Testes cobrem RN01, RN02, RN03, RN06, RN07; faltam RN04, RN05, RN08, RN09 (exercício proposto nas apostilas).
