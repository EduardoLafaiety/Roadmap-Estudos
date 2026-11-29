# 14 - CI/CD

**Objetivo:** automatizar build, teste e entrega para publicar com segurança e frequência.

## 1. Definições

- **CI (Integração Contínua)**: a cada push/PR, o sistema **compila e testa** automaticamente. Falhou → não entra.
- **CD (Entrega Contínua)**: o artefato aprovado fica **pronto para produção** (deploy com um clique).
- **CD (Implantação Contínua)**: o deploy em produção é **automático**.

```
commit → build → testes → análise → imagem Docker → deploy (homologação) → aprovação → produção
```

## 2. Por que importa

Feedback rápido, menos "big bang" de releases, rollback fácil, qualidade consistente. É uma das habilidades mais cobradas em vagas.

## 3. GitHub Actions: conceitos

| Termo | Significado |
|---|---|
| **Workflow** | Arquivo YAML em `.github/workflows/` |
| **Evento** (`on`) | O que dispara (`push`, `pull_request`, `schedule`) |
| **Job** | Conjunto de passos numa máquina (runner) |
| **Step** | Um comando ou *action* |
| **Action** | Passo reutilizável (`actions/checkout`) |
| **Secret** | Valor sensível guardado no GitHub |

## 4. O pipeline do projeto (`.github/workflows/ci.yml`)

```yaml
jobs:
  backend:   # checkout → setup Java 21 (cache Maven) → ./mvnw verify
  frontend:  # checkout → setup Node 24 (cache npm) → npm ci → ng build
  docker:    # needs: [backend, frontend] → docker compose build
```

- `needs` cria dependência: a imagem só é construída se os testes passaram.
- `cache` acelera builds.
- `npm ci` instala exatamente o `package-lock.json` (reprodutível).

## 5. Estratégias de deploy

| Estratégia | Como funciona | Risco |
|---|---|---|
| Recreate | Para a versão antiga, sobe a nova | Indisponibilidade |
| **Rolling** | Troca instância por instância | Duas versões convivem (compatibilidade!) |
| **Blue/Green** | Sobe ambiente novo inteiro e troca o tráfego | Custo dobrado temporário |
| **Canary** | Libera para 5% dos usuários e observa | Exige métricas |
| Feature flag | Código no ar, recurso desligado | Complexidade de flags |

**Migrações de banco** precisam ser compatíveis com a versão antiga e a nova (expand/contract).

## 6. Exemplo: publicar imagem no GitHub Container Registry

```yaml
  publish:
    needs: [backend, frontend]
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    permissions: { contents: read, packages: write }
    steps:
      - uses: actions/checkout@v4
      - uses: docker/login-action@v3
        with: { registry: ghcr.io, username: ${{ github.actor }}, password: ${{ secrets.GITHUB_TOKEN }} }
      - uses: docker/build-push-action@v6
        with: { context: ./backend, push: true, tags: "ghcr.io/${{ github.repository }}/backend:${{ github.sha }}" }
```
Taguear com o **SHA do commit** dá rastreabilidade exata do que está em produção.

## 7. Qualidade no pipeline (próximos passos)

- Análise estática (SonarQube, Checkstyle, SpotBugs).
- Scan de dependências (Dependabot, OWASP Dependency-Check) e imagens (Trivy).
- Cobertura mínima (JaCoCo).
- Testes E2E (Playwright).
- Proteção de branch: PR só entra com CI verde e revisão.

## 8. Exercícios

1. Quebre um teste de propósito, abra um PR e veja o CI vermelho.
2. Adicione cache e meça o ganho de tempo.
3. Adicione o job `publish` acima e envie a imagem ao GHCR.
4. Configure Dependabot para Maven e npm (`.github/dependabot.yml`).
5. Adicione um badge de status do workflow no README.
6. Explique qual estratégia de deploy você usaria para este sistema e por quê.

## Checklist

- [ ] Diferencio CI, Continuous Delivery e Deployment
- [ ] Meu pipeline roda em cada PR
- [ ] Sei o que é rollback e como fazê-lo
