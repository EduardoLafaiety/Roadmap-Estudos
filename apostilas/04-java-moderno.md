# 04 - Java Moderno (Java 8 → 21)

**Objetivo:** usar os recursos que tornam o Java conciso e seguro. Tudo abaixo está no projeto.

## 1. Lambdas e interfaces funcionais (Java 8)

Uma função anônima passada como valor.

```java
Comparator<String> porTamanho = (a, b) -> Integer.compare(a.length(), b.length());
Runnable r = () -> System.out.println("oi");
```
Interfaces úteis: `Function<T,R>`, `Predicate<T>`, `Consumer<T>`, `Supplier<T>`.
**Method reference**: `String::toUpperCase`, `TopicoResponse::de`.

## 2. Streams (Java 8)

Pipeline declarativo sobre coleções: *origem → operações intermediárias → terminal*.

```java
long concluidos = itens.stream()
    .filter(i -> i.status() == CONCLUIDO)   // intermediária (lazy)
    .count();                               // terminal (executa)

var porStatus = itens.stream().collect(Collectors.groupingBy(ProgressoTopicoResponse::status));
int horas = topicos.stream().mapToInt(Topico::getHorasEstimadas).sum();
```
Dica: stream **não é** substituto de todo `for`. Use quando deixa a intenção mais clara.

## 3. Optional (Java 8)

Representa "pode não ter valor", evitando `NullPointerException`.

```java
usuarios.findByEmail(email)
   .filter(u -> encoder.matches(senha, u.getSenhaHash()))
   .orElseThrow(() -> new RegraDeNegocioException("Credenciais invalidas."));
```
Não use `Optional` em campos de entidade nem em parâmetros.

## 4. `var` (Java 10)

Inferência local: `var lista = new ArrayList<String>();`. Use quando o tipo é óbvio pela direita.

## 5. Text blocks (Java 15)

```java
String json = """
    { "nome": "Ana" }
    """;
```
No projeto: `RelatorioService.resumoMarkdown` monta o relatório assim.

## 6. Records (Java 16)

Classe de **dados imutáveis** com construtor, getters, `equals`, `hashCode`, `toString` prontos.

```java
public record LoginRequest(@NotBlank @Email String email, @NotBlank String senha) {}
```
Perfeito para DTOs. Acesso: `req.email()`.
Pode ter validação no *compact constructor*:
```java
record Horas(int valor) { Horas { if (valor < 0) throw new IllegalArgumentException(); } }
```

## 7. Sealed classes/interfaces (Java 17)

Limitam *quem pode* implementar um tipo.

```java
public sealed interface EventoDominio {
    record UsuarioRegistrado(Long usuarioId, String nome) implements EventoDominio {}
    record TrilhaConcluida(Long usuarioId, Long trilhaId, String tituloTrilha) implements EventoDominio {}
}
```
O compilador sabe todos os subtipos → `switch` exaustivo sem `default`. Se alguém criar um evento novo e esquecer de tratá-lo, **não compila**.

## 8. Pattern matching (Java 16-21)

```java
if (obj instanceof String s && s.length() > 3) { ... }   // instanceof com binding

switch (evento) {                                         // switch com padrões
    case UsuarioRegistrado(var id, var nome) -> log(...); // record pattern (desconstrução)
    case TrilhaConcluida(var u, var t, var titulo) -> log(...);
}
```

## 9. Switch expressions (Java 14)

```java
String icone = switch (status) {
    case CONCLUIDO    -> "[x]";
    case EM_ANDAMENTO -> "[~]";
    case NAO_INICIADO -> "[ ]";
};
```
Retorna valor, sem `break`, e é exaustivo para enums.

## 10. Virtual Threads (Java 21)

Threads **baratíssimas** gerenciadas pela JVM (não pelo SO). Milhares de requisições bloqueadas em I/O (banco, HTTP) sem esgotar threads.

```java
try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
    exec.submit(() -> chamarServicoLento());
}
```
No Spring Boot 3.2+: `spring.threads.virtual.enabled=true` (já ligado no `application.yml`).
Quando ajuda: muitas chamadas de I/O. Quando **não** ajuda: processamento pesado de CPU.

## 11. Outras melhorias úteis

- `List.of()`, `Map.of()`: coleções imutáveis.
- `stream.toList()` (16): lista imutável.
- `String.formatted()`, `isBlank()`, `strip()`, `repeat()`.
- `HttpClient` nativo (11).
- Collections sequenciadas `getFirst()/getLast()` (21).

## 12. Onde ver no projeto

| Recurso | Arquivo |
|---|---|
| Records | `web/dto/Dtos.java` |
| Sealed + record patterns | `service/EventoDominio.java` |
| Streams | `MatriculaService.montar`, `RelatorioService` |
| Optional | `AuthService.login`, repositórios |
| Text blocks | `RelatorioService.resumoMarkdown` |
| Switch expression | `RelatorioService.meuProgressoMarkdown` |
| Virtual threads | `application.yml` |

## 13. Exercícios

1. Dada uma lista de tópicos, use streams para calcular horas totais, tópico mais longo e agrupar por intervalo de horas.
2. Converta uma classe de DTO com getters/setters em `record`.
3. Crie `sealed interface Forma permits Circulo, Retangulo` e calcule a área com `switch`.
4. Reescreva um método que retorna `null` para retornar `Optional`.
5. Rode 1000 tarefas que dormem 1s com threads de plataforma e com virtual threads; compare o tempo.

## Checklist

- [ ] Uso streams sem exagero
- [ ] Sei quando usar record, enum e sealed
- [ ] Explico a diferença entre virtual thread e thread de plataforma
