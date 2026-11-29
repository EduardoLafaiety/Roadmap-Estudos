# 05 - Como rodar o projeto

## Pré-requisitos

| Ferramenta | Versão | Verificar |
|---|---|---|
| JDK | 21 ou superior | `java -version` |
| Node.js | 20+ (testado com 24) | `node -v` |
| Docker (opcional) | recente | `docker --version` |

Não precisa instalar Maven: use o `mvnw` incluído.

## Opção A - Desenvolvimento (2 terminais)

```powershell
# Terminal 1: backend em http://localhost:8080 (banco H2 em memória)
cd backend
.\mvnw.cmd spring-boot:run
```

```powershell
# Terminal 2: frontend em http://localhost:4200 (proxy /api -> 8080)
cd frontend
npm install
npm start
```

Linux/macOS: `./mvnw spring-boot:run`.

## Opção B - Tudo com Docker (PostgreSQL de verdade)

```powershell
docker compose up --build
```

App: http://localhost:4200 · API/Swagger: http://localhost:8080/swagger-ui.html

Para parar e **apagar** os dados: `docker compose down -v`.

## Rodando os testes

```powershell
cd backend
.\mvnw.cmd verify
```

## Roteiro de teste manual (10 min)

1. Abra http://localhost:4200 e veja as 3 trilhas.
2. Clique em **Entrar → Quero me cadastrar** e crie sua conta.
3. Abra "Java do Zero ao Backend" e **Matricule-se**.
4. Em *Meu progresso*, tente **concluir o tópico 2** sem ter feito o 1 (a API rejeita: RN07).
5. Inicie o tópico 1, registre horas, conclua. Veja a barra subir para 20%.
6. Clique em **Ver meu relatório (.md)**.
7. Saia e entre como admin (`admin@roadmap.dev` / `Admin@12345`) e abra **Admin**.

## Problemas comuns

| Sintoma | Causa provável | Solução |
|---|---|---|
| `Port 8080 already in use` | Outro processo usa a porta | Feche-o ou `--server.port=8081` |
| Frontend com erro 404/500 em `/api` | Backend desligado | Suba o backend primeiro |
| `release version 21 not supported` | JDK antigo | Instale JDK 21+ e ajuste `JAVA_HOME` |
| Login falha após reiniciar o backend (dev) | H2 em memória perde os dados | Cadastre de novo |
| Docker: backend reinicia | Banco ainda subindo | Aguarde o healthcheck |
