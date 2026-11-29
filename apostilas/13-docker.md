# 13 - Docker

**Objetivo:** empacotar e rodar aplicações de forma idêntica em qualquer máquina.

## 1. O problema

"Na minha máquina funciona" - versões diferentes de Java, Node, banco, variáveis. Docker empacota **aplicação + dependências + configuração** numa unidade portátil.

## 2. Conceitos

| Conceito | Analogia |
|---|---|
| **Imagem** | Receita/modelo imutável (em camadas) |
| **Container** | Instância em execução da imagem (processo isolado) |
| **Dockerfile** | Arquivo que descreve como construir a imagem |
| **Registry** | "Loja" de imagens (Docker Hub, GHCR, ECR) |
| **Volume** | Disco persistente fora do container |
| **Rede** | Permite containers se encontrarem pelo nome |

**Container ≠ máquina virtual.** Compartilha o kernel do host; inicia em segundos e usa menos recursos.

## 3. Comandos essenciais

```powershell
docker build -t roadmap-backend ./backend
docker run -p 8080:8080 roadmap-backend       # -p host:container
docker ps                                     # rodando
docker logs -f <container>                    # logs
docker exec -it <container> sh                # entrar
docker stop <container>
docker images
docker system prune                           # limpar o que não é usado
```

## 4. Dockerfile do projeto, explicado

`backend/Dockerfile` usa **multi-stage build**:

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build     # estágio 1: JDK + Maven (grande)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline            # camada de cache das dependências
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre                    # estágio 2: só JRE (pequeno)
RUN useradd --system --uid 1001 app
USER app                                       # não roda como root
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
```

Por quê:
- **Camadas e cache**: copiar `pom.xml` antes do código faz o Docker reaproveitar as dependências se só o código mudou → builds muito mais rápidos.
- **Multi-stage**: a imagem final não tem Maven nem código-fonte (menor e com menos superfície de ataque).
- **Usuário não-root**: se a app for comprometida, o estrago é menor.

`frontend/Dockerfile`: estágio Node compila o Angular; estágio **nginx** serve os arquivos estáticos.

## 5. Docker Compose

`docker-compose.yml` descreve vários serviços e como se conectam:

```yaml
services:
  db:       { image: postgres:17-alpine, volumes: [pgdata:/var/lib/postgresql/data], healthcheck: ... }
  backend:  { build: ./backend, depends_on: { db: { condition: service_healthy } } }
  frontend: { build: ./frontend, ports: ["4200:80"] }
```

- Containers se comunicam **pelo nome do serviço**: o backend usa `jdbc:postgresql://db:5432/roadmap` e o nginx usa `http://backend:8080`.
- `depends_on` + `healthcheck`: só sobe a API quando o banco responde.
- **Volume** `pgdata`: dados persistem.
- Variáveis `${DB_PASSWORD:-roadmap}`: valor vindo do ambiente ou padrão.

```powershell
docker compose up --build        # sobe tudo
docker compose logs -f backend
docker compose down              # para (mantém dados)
docker compose down -v           # para e APAGA volumes
```

## 6. Boas práticas

- Imagens base pequenas e com versão fixa (nunca `latest` em produção).
- Um processo por container.
- Segredos por variável/secret, **nunca** dentro da imagem.
- `.dockerignore` para não copiar `node_modules`, `target`, `.git`.
- Escanear imagens (Trivy).
- Logs na saída padrão (stdout), não em arquivo.
- Containers são **descartáveis**: estado fica em volume/banco.

## 7. Do Compose ao Kubernetes (visão geral)

Compose = uma máquina. **Kubernetes** orquestra containers em vários servidores: réplicas, auto-recuperação, rolling updates, balanceamento. Conceitos: *Pod, Deployment, Service, Ingress, ConfigMap, Secret*. Estude depois que dominar Docker.

## 8. Onde ver no projeto

`backend/Dockerfile`, `frontend/Dockerfile`, `frontend/nginx.conf`, `docker-compose.yml`.

## 9. Exercícios

1. Suba tudo com `docker compose up --build` e cadastre um aluno.
2. Rode `docker compose down` e `up` de novo: o aluno continua? Agora com `down -v`: e agora? Explique.
3. Reduza o tamanho da imagem do backend (veja `docker images`). Compare com e sem multi-stage.
4. Crie um `.dockerignore` para cada serviço.
5. Faça o backend falhar ao iniciar sem `JWT_SECRET` no perfil `prod` (boa prática de segurança).
6. Acesse o Postgres do container: `docker compose exec db psql -U roadmap` e rode `\dt`.

## Checklist

- [ ] Explico imagem x container
- [ ] Entendo cada linha do Dockerfile
- [ ] Subi o sistema com Compose
