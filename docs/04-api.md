# 04 - Referência da API

Base: `http://localhost:8080`. Documentação interativa: `/swagger-ui.html`. Corpo e resposta em JSON.
Rotas protegidas exigem `Authorization: Bearer <token>`.

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/registro` | público | Cria conta de aluno e devolve token |
| POST | `/api/auth/login` | público | Autentica e devolve token |
| GET | `/api/trilhas` | público | Lista trilhas publicadas |
| GET | `/api/trilhas/{id}` | público | Detalha uma trilha com tópicos |
| POST | `/api/trilhas` | ADMIN | Cria trilha (nasce não publicada) |
| POST | `/api/trilhas/{id}/topicos` | ADMIN | Adiciona tópico ao final |
| POST | `/api/trilhas/{id}/publicar` | ADMIN | Publica (RN06) |
| GET | `/api/matriculas` | logado | Minhas matrículas com progresso |
| POST | `/api/matriculas/trilha/{id}` | logado | Matricula-se (RN03, RN08) |
| PUT | `/api/matriculas/trilha/{id}/topicos/{topicoId}` | logado | Atualiza progresso (RN04, 05, 07, 09) |
| GET | `/api/relatorios/meu-progresso.md` | logado | Relatório pessoal em Markdown |
| GET | `/api/relatorios/resumo` | ADMIN | Indicadores em JSON |
| GET | `/api/relatorios/geral.md` | ADMIN | Relatório geral em Markdown |

## Exemplos (PowerShell)

```powershell
# registrar
$r = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/registro `
  -ContentType 'application/json' `
  -Body '{"nome":"Ana","email":"ana@teste.com","senha":"senha12345"}'
$h = @{ Authorization = "Bearer $($r.token)" }

# matricular na trilha 1 e iniciar o topico 1
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/matriculas/trilha/1 -Headers $h
Invoke-RestMethod -Method Put  -Uri http://localhost:8080/api/matriculas/trilha/1/topicos/1 -Headers $h `
  -ContentType 'application/json' -Body '{"status":"EM_ANDAMENTO","horasAdicionais":2}'

# relatorio em markdown
Invoke-RestMethod -Uri http://localhost:8080/api/relatorios/meu-progresso.md -Headers $h
```

## Formato de erro (RFC 7807)

```json
{ "type": "about:blank", "title": "Regra de negocio violada", "status": 422,
  "detail": "RN07: conclua antes o topico 1 (Logica de programacao)." }
```

| Status | Quando |
|---|---|
| 400 | Validação de campos (`campos` lista cada erro) |
| 401 | Sem token / token inválido ou expirado |
| 403 | Logado, mas sem permissão (ex.: aluno em rota ADMIN) |
| 404 | Recurso não existe |
| 409 | Conflito de integridade no banco |
| 422 | Regra de negócio violada |

## Conta de administrador (apenas desenvolvimento)

`admin@roadmap.dev` / `Admin@12345` (definida por `ADMIN_SENHA`; **troque em qualquer ambiente real**).
