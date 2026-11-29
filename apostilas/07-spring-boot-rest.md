# 07 - Spring Boot e APIs REST

**Objetivo:** construir uma API REST profissional e entender a "mágica" por trás das anotações.

## 1. HTTP em 5 minutos

Requisição = **método + URL + cabeçalhos + corpo**. Resposta = **status + cabeçalhos + corpo**.

| Método | Uso | Idempotente? |
|---|---|---|
| GET | ler | sim |
| POST | criar / ação | não |
| PUT | substituir/atualizar | sim |
| PATCH | atualizar parcialmente | depende |
| DELETE | remover | sim |

| Status | Significado |
|---|---|
| 200 / 201 / 204 | OK / Criado / Sem conteúdo |
| 400 | Requisição inválida |
| 401 / 403 | Não autenticado / sem permissão |
| 404 | Não encontrado |
| 409 | Conflito |
| 422 | Entidade não processável (regra de negócio) |
| 500 | Erro do servidor (bug) |

## 2. REST: princípios práticos

- **Recursos como substantivos no plural**: `/api/trilhas`, não `/api/buscarTrilhas`.
- Verbos HTTP expressam a ação.
- **Stateless**: cada requisição carrega tudo de que precisa (token).
- Versionamento quando necessário (`/api/v2/...`).
- Erros padronizados (RFC 7807 - `ProblemDetail`).
- Paginação em listas grandes (`?page=0&size=20`).

## 3. Spring Boot: o que acontece ao iniciar

1. `@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`.
2. O Spring **varre** as classes, encontra `@Component/@Service/@RestController...` e cria **beans** (objetos gerenciados) num *contêiner*.
3. **Auto-configuração**: vê as dependências no classpath (ex.: H2, Web) e configura sozinho (DataSource, servidor Tomcat embutido...).
4. Injeta as dependências pelos construtores.
5. Sobe o Tomcat na porta 8080.

### Estereótipos
| Anotação | Papel |
|---|---|
| `@RestController` | Camada web (JSON) |
| `@Service` | Regra de aplicação |
| `@Repository` / Spring Data | Acesso a dados |
| `@Configuration` + `@Bean` | Definir objetos manualmente (`SecurityConfig`) |
| `@Component` | Genérico |

## 4. Controller

```java
@RestController
@RequestMapping("/api/trilhas")
public class TrilhaController {
    @GetMapping("/{id}")
    public TrilhaResponse buscar(@PathVariable Long id) { ... }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TrilhaResponse criar(@Valid @RequestBody TrilhaRequest req) { ... }
}
```
- `@PathVariable`: parte da URL. `@RequestParam`: `?x=1`. `@RequestBody`: JSON → objeto.
- O Jackson converte JSON ↔ records automaticamente.

## 5. Validação

```java
public record RegistroRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8, max = 72) String senha) {}
```
`@Valid` ativa. Se falhar → `MethodArgumentNotValidException` → `TratadorDeErros` responde **400** com a lista de campos.

**Dois níveis de validação:** *formato* (Bean Validation, na borda) e *regra de negócio* (domínio/serviço).

## 6. Tratamento global de erros

`@RestControllerAdvice` captura exceções de qualquer controller e converte em resposta padronizada:

```java
@ExceptionHandler(RegraDeNegocioException.class)
ProblemDetail regra(RegraDeNegocioException ex) { return problema(UNPROCESSABLE_ENTITY, ...); }
```
O cliente recebe sempre o mesmo formato, e **nunca** um stack trace.

## 7. Camadas e transações

- Controller **não** acessa repositório diretamente.
- `@Transactional` no serviço. `readOnly = true` para consultas (otimiza).
- Evite `@Transactional` no controller.
- Chamada a método `@Transactional` da *própria classe* não passa pelo proxy (armadilha!).

## 8. Configuração

`application.yml` + **perfis** (`application-prod.yml`) + variáveis de ambiente:

```yaml
app:
  jwt:
    secret: ${JWT_SECRET:valor-padrao-dev}   # em prod vem do ambiente
```
Ordem de precedência (resumo): argumentos de linha de comando > variáveis de ambiente > `application-{perfil}.yml` > `application.yml`.

## 9. Actuator e OpenAPI

- `GET /actuator/health` → `{"status":"UP"}` (Kubernetes e load balancers usam).
- Swagger UI em `/swagger-ui.html`: teste a API no navegador.

## 10. Eventos

`ApplicationEventPublisher.publishEvent(...)` desacopla "o que aconteceu" de "quem reage". Hoje o ouvinte só faz log; amanhã envia e-mail ou gera certificado sem alterar o `MatriculaService`.

## 11. Onde ver no projeto

| Tema | Arquivo |
|---|---|
| Controllers | `web/Controllers.java` |
| DTOs + validação | `web/dto/Dtos.java` |
| Erros | `exception/TratadorDeErros.java` |
| Transações | `service/*Service.java` |
| Configuração | `application.yml`, `application-prod.yml` |
| Eventos | `service/EventoDominio.java` |

## 12. Exercícios

1. Adicione `GET /api/trilhas?nivel=INICIANTE` (filtro com `@RequestParam`).
2. Adicione paginação com `Pageable` em `GET /api/trilhas`.
3. Crie `DELETE /api/matriculas/trilha/{id}` (cancelar matrícula) com sua regra de negócio e teste.
4. Implemente um endpoint `GET /api/trilhas/{id}/estatisticas` com total de alunos e taxa de conclusão.
5. Faça o `TratadorDeErros` tratar `Exception` genérica com 500 sem vazar detalhes internos (e logar a causa).
6. Documente os endpoints novos com `@Operation` do springdoc.

## Checklist

- [ ] Explico o ciclo de vida de uma requisição
- [ ] Sei a diferença de 400, 401, 403, 404, 422
- [ ] Criei um endpoint novo com teste
