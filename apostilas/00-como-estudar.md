# 00 - Como estudar e plano de 24 semanas

## 1. Princípios que funcionam

1. **Escreva código todo dia** (mesmo 30 minutos). Constância vence maratona.
2. **Ler não é aprender.** Depois de cada conceito, feche o material e reescreva sozinho.
3. **Erros são o treino.** Leia a mensagem de erro *inteira*, de baixo para cima; a causa raiz costuma estar no último `Caused by`.
4. **Faça projetos pequenos** antes de mexer em projetos grandes.
5. **Explique em voz alta** (técnica do patinho de borracha): se não consegue explicar, não entendeu.
6. **Repetição espaçada**: revise em 1 dia, 1 semana, 1 mês.
7. **Não decore sintaxe**, entenda o *porquê*. Sintaxe se consulta; raciocínio se treina.

## 2. Ambiente mínimo

- JDK 21, Node 20+, Git, Docker, VS Code ou IntelliJ IDEA Community.
- Conta no GitHub (seu portfólio).

## 3. Plano de 24 semanas (~10h/semana)

| Semanas | Foco | Entregável |
|---|---|---|
| 1-2 | Lógica + Java básico | 10 exercícios de lógica resolvidos |
| 3-4 | POO | Mini-sistema de biblioteca no console |
| 5-6 | Java moderno + coleções/streams | Refatorar o mini-sistema com streams e records |
| 7-8 | SQL + JPA | Modelo de dados do projeto desenhado e consultado |
| 9-11 | Spring Boot + REST | Reproduzir um CRUD de Trilhas sozinho |
| 12 | Segurança + testes | Login JWT e 10 testes |
| 13 | Git/GitHub | Projeto no GitHub com PRs e commits claros |
| 14-15 | TypeScript | Exercícios de tipos |
| 16-18 | Angular | Telas de login e trilhas funcionando |
| 19 | Docker | `docker compose up` rodando tudo |
| 20 | CI/CD | Pipeline verde no GitHub Actions |
| 21-22 | Nuvem | Deploy em um serviço gratuito/barato |
| 23 | Observabilidade | Logs estruturados e métricas |
| 24 | Portfólio | README, demo, currículo e LinkedIn |

## 4. Como estudar *este* projeto

1. Rode (docs/05). Use a aplicação como usuário.
2. Leia `docs/01-regras-de-negocio.md` e entenda *o quê* o sistema faz.
3. Siga uma requisição de ponta a ponta (docs/02, seção 2).
4. Quebre de propósito: remova uma validação e veja qual teste falha.
5. Implemente uma melhoria do backlog (docs/01, seção 8). Essa é a prova de aprendizado.

## 5. Quando travar

1. Reproduza o problema no menor exemplo possível.
2. Leia o erro completo.
3. Pesquise o erro entre aspas + nome da tecnologia.
4. Documentação oficial antes de tutorial aleatório.
5. Pergunte (Stack Overflow, comunidades) mostrando: o que tentou, código mínimo, erro completo.

## Checklist

- [ ] Ambiente instalado e `java -version` / `node -v` funcionando
- [ ] Projeto rodando
- [ ] Repositório próprio no GitHub criado
