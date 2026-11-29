# 08 - Segurança: senhas, JWT e OWASP

**Objetivo:** não cometer os erros que derrubam sistemas reais.

## 1. Conceitos

| Termo | Pergunta que responde |
|---|---|
| **Autenticação** (*authn*) | Quem é você? (login) |
| **Autorização** (*authz*) | O que você pode fazer? (papéis/permissões) |
| **Confidencialidade** | Só quem deve vê? (HTTPS, criptografia) |
| **Integridade** | Dado não foi alterado? (assinatura) |
| **Disponibilidade** | O sistema está no ar? |

## 2. Senhas

- **Nunca** guarde senha em texto nem com hash rápido (MD5/SHA-1).
- Use hash **lento com salt**: BCrypt, Argon2, scrypt.
- *Salt* = valor aleatório por senha → mesmo texto gera hashes diferentes → derrota "tabelas arco-íris".

```java
encoder.encode("senha12345")         // $2a$10$... (inclui salt e custo)
encoder.matches("senha12345", hash)  // true/false
```
Limite de tamanho (72 bytes no BCrypt) já está em `@Size(max = 72)`.

## 3. JWT (JSON Web Token)

Três partes em Base64URL: `header.payload.assinatura`.

```
header:    {"alg":"HS256"}
payload:   {"sub":"7","email":"ana@x.com","papel":"ALUNO","exp":1730000000}
assinatura: HMAC-SHA256(header.payload, segredo)
```

- O payload é **legível por qualquer um** (só Base64). **Não coloque segredos nele.**
- A assinatura garante que não foi alterado. O servidor valida assinatura e `exp`.
- **Stateless**: o servidor não precisa guardar sessão.
- Desvantagem: não dá para "revogar" um token já emitido (mitigue com expiração curta + refresh token, ou lista de bloqueio).
- Onde guardar no navegador: `localStorage` é simples (usado aqui) mas exposto a XSS; cookie `HttpOnly + Secure + SameSite` é mais seguro, porém exige proteção CSRF.

### Fluxo no projeto
1. `POST /api/auth/login` → `AuthService` valida a senha → `JwtService.gerar`.
2. Angular guarda o token (`AuthService` do front) e o interceptor envia `Authorization: Bearer ...`.
3. O Spring Security (Resource Server) valida cada requisição.
4. `@PreAuthorize("hasRole('ADMIN')")` protege rotas administrativas.

## 4. OWASP Top 10 (visão prática)

| Risco | Em português simples | Defesa neste projeto |
|---|---|---|
| Broken Access Control | Acessar o que não pode | `@PreAuthorize`; o id do usuário vem do **token**, nunca do corpo da requisição |
| Cryptographic Failures | Dados sensíveis expostos | BCrypt; segredo via variável de ambiente; HTTPS em produção |
| Injection (SQL) | Entrada vira comando | JPA/queries parametrizadas; **nunca** concatene SQL |
| Insecure Design | Falha no desenho | Regras no domínio + constraints no banco |
| Security Misconfiguration | Config padrão/insegura | Perfil `prod`, sem console H2, sem senha admin padrão |
| Vulnerable Components | Dependências com falha | Atualizar; `mvn versions:display-dependency-updates`; Dependabot |
| Authentication Failures | Login fraco | Mensagem genérica, hash forte, (backlog) rate limit/2FA |
| Logging Failures | Sem rastro | Logs de eventos (sem logar senha/token!) |

### XSS e CSRF
- **XSS**: injetar script na página. O Angular escapa o HTML por padrão (não use `innerHTML` com dados do usuário sem sanitizar).
- **CSRF**: site malicioso dispara ação usando seu cookie. Com JWT em header (não cookie automático) e API stateless, o risco cai; se usar cookie, ative proteção CSRF.

## 5. CORS

Navegador bloqueia chamadas entre **origens** diferentes (esquema+host+porta) a menos que o servidor permita. `SecurityConfig.cors` libera só `http://localhost:4200`. **Nunca** use `*` com credenciais.

## 6. Segredos

- Nunca no Git. Use variáveis de ambiente / cofre (Vault, Secrets Manager).
- Se vazou: **rotacione** (gere novo). Apagar do histórico não basta.
- `.env` está no `.gitignore`.

## 7. Checklist de produção

- [ ] HTTPS obrigatório
- [ ] `JWT_SECRET` forte (≥ 32 bytes aleatórios) e fora do repositório
- [ ] Sem usuário admin padrão
- [ ] Rate limit em `/api/auth/*`
- [ ] Cabeçalhos de segurança (HSTS, CSP)
- [ ] Dependências atualizadas e scan (Dependabot/Trivy)
- [ ] Backups testados

## 8. Exercícios

1. Decodifique um token do projeto em jwt.io e identifique as claims.
2. Altere o `papel` no payload à mão e envie: por que o servidor rejeita?
3. Escreva um teste que garante 403 de ALUNO em `/api/relatorios/resumo` (já existe: leia e explique).
4. Implemente limite de 5 tentativas de login por e-mail em 15 minutos.
5. Adicione o papel `PROFESSOR` que pode criar trilhas mas não ver o relatório geral.
6. Pesquise: por que `Math.random()` não serve para gerar tokens?

## Checklist

- [ ] Sei por que não se guarda senha em texto
- [ ] Explico as 3 partes de um JWT
- [ ] Reconheço injeção, XSS e CSRF
