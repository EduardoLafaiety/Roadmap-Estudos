# 10 - Git e GitHub

**Objetivo:** versionar código e colaborar como em empresas.

## 1. O que é Git?

Sistema de **controle de versão distribuído**: guarda o histórico de mudanças, permite voltar no tempo e trabalhar em paralelo (branches).

## 2. Os três lugares

```
Working directory  --git add-->  Staging area  --git commit-->  Repositório local  --git push-->  GitHub
   (seus arquivos)             (o que vai no commit)             (histórico)                  (remoto)
```

## 3. Comandos do dia a dia

```bash
git init                         # inicia repositório
git status                       # o que mudou?
git add arquivo.java             # prepara (git add . = tudo)
git commit -m "feat: cria tela de login"
git log --oneline --graph        # histórico
git diff                         # mudanças não preparadas
git switch -c feature/relatorio  # cria e troca de branch
git push -u origin feature/relatorio
git pull                         # traz mudanças do remoto
git merge main                   # integra
git restore arquivo              # descarta mudanças locais
git stash / git stash pop        # guarda trabalho temporariamente
```

## 4. Branches e fluxo de trabalho

**GitHub Flow** (simples e comum):
1. `main` está sempre estável.
2. Crie uma branch por tarefa (`feature/...`, `fix/...`).
3. Commits pequenos e frequentes.
4. Abra um **Pull Request (PR)**: o CI roda, colegas revisam.
5. Após aprovação, *merge* na `main`.

## 5. Bons commits

Convenção **Conventional Commits**:

```
feat: adiciona relatório geral em markdown
fix: corrige cálculo do percentual quando não há tópicos
docs: atualiza regras de negócio
refactor: extrai montagem de MatriculaResponse
test: cobre RN07
chore: atualiza dependências
```
Regras: mensagem no imperativo, explica o **porquê**, um assunto por commit.

## 6. Conflitos de merge

Ocorrem quando duas pessoas mudam as mesmas linhas.

```
<<<<<<< HEAD
sua versão
=======
versão deles
>>>>>>> outra-branch
```
Edite deixando o resultado correto, remova os marcadores, `git add` e `git commit`. Reduza conflitos com PRs pequenos e `git pull` frequente.

## 7. `.gitignore`

Lista do que **não** versionar: `target/`, `node_modules/`, `.env`, segredos. Veja o do projeto.

## 8. Desfazendo coisas (do mais seguro ao mais perigoso)

| Situação | Comando |
|---|---|
| Descartar mudanças de um arquivo | `git restore arquivo` |
| Desfazer último commit mantendo mudanças | `git reset --soft HEAD~1` |
| Criar commit que desfaz outro (histórico público) | `git revert <hash>` |
| Reescrever histórico | `git reset --hard` / `rebase` (**nunca** em branch compartilhada) |

## 9. Primeiros passos com este projeto

```bash
git init
git add .
git commit -m "feat: projeto inicial RoadMap Estudos"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/roadmap-estudos.git
git push -u origin main
```

## 10. GitHub como portfólio

- README claro (o que é, como rodar, prints, tecnologias).
- Commits e PRs organizados.
- Badge do CI verde.
- Issues e Projects para organizar o backlog.

## 11. Exercícios

1. Crie o repositório do projeto no GitHub e faça push.
2. Crie a branch `feature/teste-rn05`, adicione testes e abra um PR para você mesmo.
3. Provoque um conflito de propósito (edite a mesma linha em duas branches) e resolva.
4. Use `git bisect` ou `git log -S` para achar quando uma linha foi introduzida.
5. Configure proteção da `main` exigindo CI verde.

## Checklist

- [ ] Sei add/commit/push/pull
- [ ] Trabalho com branches e PRs
- [ ] Resolvi um conflito
