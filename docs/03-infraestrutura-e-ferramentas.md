# 03 - Infraestrutura e Ferramentas (o que é cada coisa e por quê)

Escrito para quem está começando. Para cada ferramenta: **o que é**, **por que está aqui** e **o que você usaria no lugar**.

## 1. Mapa do projeto

```
RoadMap Estudos/
├── backend/            API em Java (Spring Boot)
│   ├── pom.xml         lista de dependências e build (Maven)
│   ├── Dockerfile      receita da imagem do backend
│   └── src/            código e testes
├── frontend/           Interface em Angular
│   ├── Dockerfile      receita da imagem do frontend
│   ├── nginx.conf      configuração do servidor web
│   └── proxy.conf.json atalho de desenvolvimento
├── docker-compose.yml  sobe banco + backend + frontend juntos
├── .github/workflows/  pipeline de CI
├── docs/               regras de negócio, arquitetura, relatórios
└── apostilas/          material de estudo
```

## 2. Backend

| Ferramenta | O que é | Por que está aqui | Alternativas |
|---|---|---|---|
| **Java 21 (LTS)** | Linguagem + máquina virtual (JVM). *LTS* = suporte de longo prazo | Dominante em empresas grandes, bancos, varejo; tipagem forte; ecossistema enorme | Kotlin, C#, Go, Node/TS |
| **Maven** | Gerencia dependências e o build (`pom.xml`) | Padrão do mercado, convenção sobre configuração | Gradle |
| **Maven Wrapper (`mvnw`)** | Script que baixa a versão certa do Maven | Qualquer pessoa/CI builda sem instalar Maven | - |
| **Spring Boot 3** | Framework que monta a aplicação com configuração mínima | Padrão de fato em Java corporativo; injeção de dependência, web, segurança, dados | Quarkus, Micronaut |
| **Spring Web** | Cria endpoints REST (`@RestController`) | Expor a API em JSON | - |
| **Spring Data JPA + Hibernate** | Mapeia classes Java ↔ tabelas (ORM) | Menos SQL repetitivo; repositórios prontos | JDBC puro, jOOQ, MyBatis |
| **Bean Validation** | Anotações `@NotBlank`, `@Email`... | Rejeitar entrada inválida cedo | - |
| **Spring Security + OAuth2 Resource Server** | Autenticação e autorização; valida JWT | Segurança é difícil: use biblioteca madura | Keycloak, Auth0 |
| **JWT** | Token assinado com os dados do usuário | API stateless, escalável | Sessão em servidor |
| **BCrypt** | Algoritmo de hash de senha | Lento de propósito → dificulta força bruta | Argon2 |
| **Flyway** | Versiona o schema do banco em arquivos SQL | Banco evolui junto do código, com histórico e repetibilidade | Liquibase |
| **H2** | Banco em memória | Desenvolvimento e testes rápidos, zero instalação | Testcontainers (Postgres real) |
| **PostgreSQL** | Banco relacional de produção | Robusto, open source, muito usado | MySQL, Oracle, SQL Server |
| **Actuator** | Endpoints de saúde/métricas (`/actuator/health`) | Orquestradores e monitoramento precisam saber se a app está viva | - |
| **springdoc-openapi** | Gera documentação da API (Swagger UI) | Contrato vivo e testável no navegador | - |
| **JUnit 5 + AssertJ + MockMvc** | Testes | Garantir que as regras funcionam e continuam funcionando | Mockito, Testcontainers |

## 3. Frontend

| Ferramenta | O que é | Por que está aqui |
|---|---|---|
| **Node.js / npm** | Executa JavaScript fora do navegador / gerenciador de pacotes | O Angular CLI roda sobre ele |
| **Angular** | Framework completo (rotas, HTTP, formulários, DI) | Opinativo e estruturado, comum em corporações e combina com Java |
| **TypeScript** | JavaScript com tipos | Erros aparecem ao compilar, não em produção |
| **Signals** | Estado reativo simples | Atualização eficiente da tela |
| **RxJS** | Fluxos assíncronos (`Observable`) | É o que o `HttpClient` devolve |
| **Angular CLI (`ng`)** | Cria, serve e compila projetos | Padroniza o fluxo |

## 4. Entrega e operação (DevOps)

| Ferramenta | O que é | Por que está aqui |
|---|---|---|
| **Git** | Controle de versão | Histórico, colaboração, branches |
| **GitHub Actions** | Automação de pipeline (CI) | A cada push: compila e testa. "Se não passa no CI, não entra" |
| **Docker** | Empacota app + dependências numa *imagem* que roda igual em qualquer lugar | Fim do "na minha máquina funciona" |
| **Dockerfile multi-stage** | Receita em 2 estágios: build e runtime | Imagem final pequena e sem ferramentas de build (mais segura) |
| **Docker Compose** | Orquestra vários containers com um arquivo | Sobe banco + API + web com um comando |
| **nginx** | Servidor web / proxy reverso | Serve os arquivos estáticos do Angular e encaminha `/api` ao backend |
| **Volume (`pgdata`)** | Disco persistente do container | Dados do banco não somem ao recriar o container |
| **Variáveis de ambiente** | Configuração fora do código | Segredos e endereços mudam por ambiente (12-Factor App) |
| **Healthcheck** | Teste de "está pronto?" | O backend só inicia depois que o Postgres responde |

## 5. Os 3 ambientes

| Ambiente | Banco | Perfil Spring | Como roda |
|---|---|---|---|
| Desenvolvimento | H2 em memória | padrão | `./mvnw spring-boot:run` + `npm start` |
| Teste/CI | H2 em memória | padrão | `./mvnw verify` |
| Produção-like | PostgreSQL | `prod` | `docker compose up --build` |

## 6. Caminho para a nuvem (não implementado, mas planejado)

1. Publicar imagens num registry (GitHub Container Registry / ECR).
2. Banco gerenciado (RDS / Cloud SQL) em vez de container.
3. Rodar containers em serviço gerenciado (ECS, Cloud Run, Azure Container Apps) ou Kubernetes.
4. Segredos em um cofre (Secrets Manager / Key Vault), nunca no repositório.
5. HTTPS com certificado automático e domínio.
6. Logs e métricas centralizados (ver `apostilas/17-observabilidade.md`).
7. Infra como código (Terraform) para recriar tudo por arquivo.

## 7. Glossário rápido

- **API**: contrato pelo qual um programa conversa com outro.
- **REST**: estilo de API usando verbos HTTP (GET, POST, PUT, DELETE) sobre recursos (`/trilhas/1`).
- **DTO**: objeto só para transportar dados pela API (não é a entidade do banco).
- **ORM**: converte objetos ↔ linhas de tabelas.
- **Injeção de dependência**: o framework entrega os objetos de que a classe precisa, em vez dela criá-los.
- **Transação**: conjunto de operações que ou acontece tudo, ou nada (ACID).
- **Stateless**: o servidor não guarda estado entre requisições.
- **CI/CD**: integração contínua / entrega contínua.
- **Container**: processo isolado com seu próprio sistema de arquivos; mais leve que máquina virtual.
- **Imagem**: modelo imutável a partir do qual containers são criados.
