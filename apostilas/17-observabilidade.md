# 17 - Observabilidade e Operação

**Objetivo:** saber o que seu sistema está fazendo em produção e agir antes do usuário reclamar.

## 1. Os três pilares

| Pilar | Pergunta | Ferramentas |
|---|---|---|
| **Logs** | O que aconteceu? | Logback, ELK/OpenSearch, Loki, CloudWatch |
| **Métricas** | Quanto/quão rápido? | Micrometer, Prometheus, Grafana |
| **Traces** | Por onde a requisição passou? | OpenTelemetry, Jaeger, Tempo |

## 2. Logs bem feitos

- Níveis: `ERROR` (precisa de ação), `WARN` (estranho), `INFO` (marcos de negócio), `DEBUG` (diagnóstico).
- **Estruturados (JSON)** para busca: `{"evento":"trilha_concluida","usuario":7}`.
- **Nunca** logue senha, token, dados pessoais sensíveis.
- Use **correlation id** para seguir uma requisição entre serviços.
- SLF4J (`LoggerFactory.getLogger(...)`) com placeholders: `log.info("Usuario {} concluiu {}", id, titulo)`.

No projeto: `EventoDominio.Ouvinte` e `AdminInicial`.

## 3. Métricas com Actuator + Micrometer

Habilitado: `/actuator/health`, `/actuator/info`, `/actuator/metrics`. Para Prometheus:

```xml
<dependency><groupId>io.micrometer</groupId><artifactId>micrometer-registry-prometheus</artifactId></dependency>
```
```yaml
management.endpoints.web.exposure.include: health,info,metrics,prometheus
```
Métrica de negócio própria:

```java
Counter.builder("trilhas.concluidas").register(registry).increment();
```

### Os "4 sinais de ouro" (Google SRE)
1. **Latência** (tempo de resposta, p95/p99)
2. **Tráfego** (requisições/s)
3. **Erros** (taxa de 5xx)
4. **Saturação** (CPU, memória, conexões do pool)

## 4. Health checks

- **Liveness**: "o processo está vivo?" (se não, reinicie).
- **Readiness**: "pode receber tráfego?" (banco conectado). Orquestradores usam isso para rolling updates.

## 5. SLI, SLO, SLA

- **SLI**: métrica (ex.: % de requisições < 300 ms).
- **SLO**: meta interna (99,5% em 30 dias).
- **SLA**: contrato com o cliente (e consequências).
- **Error budget**: quanto de falha ainda é permitido; acabou → priorize estabilidade.

## 6. Alertas

Alerte sobre **sintomas que o usuário sente** (erro 5xx alto, latência), não sobre cada causa possível. Todo alerta deve ser acionável; senão vira ruído ("fadiga de alerta").

## 7. Incidentes

1. **Detectar** (alerta) → 2. **Mitigar** (rollback, desligar flag) → 3. **Comunicar** → 4. **Corrigir a causa** → 5. **Post-mortem sem culpados**: linha do tempo, causa raiz, ações para não repetir.

## 8. Backup e recuperação

- **RPO**: quanto dado posso perder. **RTO**: em quanto tempo volto.
- Backup que nunca foi restaurado **não é backup**: teste a restauração.

## 9. Observando o projeto agora

```powershell
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics/http.server.requests
```
Ligue `logging.level.org.hibernate.SQL=DEBUG` para ver as queries (ótimo para caçar N+1).

## 10. Exercícios

1. Adicione o registry do Prometheus e consulte `/actuator/prometheus`.
2. Suba Prometheus + Grafana via Compose e monte um painel com os 4 sinais.
3. Crie uma métrica `matriculas.criadas` e incremente em `MatriculaService.matricular`.
4. Faça logs em JSON e inclua um correlation id por requisição (filtro).
5. Simule um incidente (derrube o banco) e escreva um post-mortem.
6. Defina 2 SLOs para este sistema.

## Checklist

- [ ] Diferencio logs, métricas e traces
- [ ] Conheço os 4 sinais de ouro
- [ ] Escrevi um post-mortem de treino
