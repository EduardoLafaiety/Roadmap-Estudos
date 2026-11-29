# RoadMap Estudos

Plataforma de **trilhas de estudo com acompanhamento de progresso**, construída como projeto completo e didático: **Java 21 + Spring Boot** no backend, **Angular** no frontend, **PostgreSQL**, **Docker** e **CI/CD**. Acompanha **apostilas** que ensinam do zero (lógica, POO) até nuvem e DevOps.

> Pensado para quem está começando e quer entender **tudo**: o que cada ferramenta é, por que foi escolhida e onde ela aparece no código.

## O que o sistema faz

- Cadastro e login (JWT) de alunos; administrador gerencia o catálogo.
- Trilhas com tópicos em ordem; matrícula; registro de status e horas por tópico.
- Regras de negócio reais (ordem sequencial, matrícula única, tópico concluído não reabre...).
- Relatórios em **Markdown** gerados pela API (aluno e administrador).

## Comece por aqui

| Quero... | Leia |
|---|---|
| Rodar o projeto | [docs/05-como-rodar.md](docs/05-como-rodar.md) |
| Entender o negócio | [docs/01-regras-de-negocio.md](docs/01-regras-de-negocio.md) |
| Entender a arquitetura | [docs/02-arquitetura.md](docs/02-arquitetura.md) |
| Saber o que é cada ferramenta e por quê | [docs/03-infraestrutura-e-ferramentas.md](docs/03-infraestrutura-e-ferramentas.md) |
| Ver a API | [docs/04-api.md](docs/04-api.md) |
| Ver as decisões | [docs/06-decisoes.md](docs/06-decisoes.md) |
| Ver relatórios de exemplo | [docs/relatorios/](docs/relatorios/) |
| **Estudar do zero** | [apostilas/README.md](apostilas/README.md) |

## Execução rápida

```powershell
docker compose up --build
```
App em http://localhost:4200 · Swagger em http://localhost:8080/swagger-ui.html

Sem Docker: veja [docs/05-como-rodar.md](docs/05-como-rodar.md) (backend `mvnw spring-boot:run`, frontend `npm start`).

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security (JWT), Bean Validation, Flyway, springdoc-openapi, Actuator |
| Dados | PostgreSQL (prod) · H2 (dev/teste) |
| Frontend | Angular (standalone, signals, lazy loading), TypeScript |
| Entrega | Docker (multi-stage), Docker Compose, nginx, GitHub Actions |
| Testes | JUnit 5, AssertJ, MockMvc |

## Recursos modernos do Java demonstrados

Records · Sealed interfaces · Pattern matching e record patterns · Switch expressions · Text blocks · Streams · Optional · Virtual Threads. Mapa completo em [docs/02-arquitetura.md](docs/02-arquitetura.md).

## Estrutura

```
backend/      API Spring Boot (+ testes, Dockerfile, migrations Flyway)
frontend/     Angular (+ Dockerfile, nginx.conf, proxy de dev)
docs/         regras de negócio, arquitetura, infraestrutura, API, decisões, relatórios
apostilas/    material de estudo do básico ao avançado
docker-compose.yml   ·   .github/workflows/ci.yml
```

## Conta de administrador (apenas desenvolvimento)

`admin@roadmap.dev` / `Admin@12345`. Em qualquer ambiente real defina `ADMIN_SENHA` e `JWT_SECRET`.

## Próximos passos sugeridos

Implemente itens do backlog em [docs/01-regras-de-negocio.md](docs/01-regras-de-negocio.md#8-ideias-de-evolução-backlog) e os exercícios finais de cada apostila. Esse é o caminho para transformar o projeto em portfólio.
