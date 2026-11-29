# 06 - SQL, Bancos Relacionais e JPA

**Objetivo:** modelar dados, consultar com SQL e mapear com JPA/Hibernate sem cair nas armadilhas clássicas.

## 1. Banco relacional

Dados em **tabelas** (linhas = registros, colunas = atributos), ligadas por **chaves**.

- **PK** (chave primária): identifica a linha. `id BIGINT ... PRIMARY KEY`
- **FK** (chave estrangeira): referência a outra tabela. `trilha_id REFERENCES trilha(id)`
- **UNIQUE / NOT NULL / CHECK**: regras garantidas pelo banco.
- **Índice**: estrutura (B-Tree) que acelera buscas, ao custo de escrita um pouco mais lenta.

## 2. Modelagem (relacionamentos)

| Tipo | Como se implementa | Exemplo |
|---|---|---|
| 1-N | FK no lado "N" | `topico.trilha_id` |
| N-N | tabela associativa | `matricula` liga `usuario` e `trilha` |
| 1-1 | FK `UNIQUE` | perfil de usuário |

**Normalização** (resumo): não repita dado; cada fato em um só lugar (evita inconsistência).

## 3. SQL essencial

```sql
-- consultar
SELECT titulo, nivel FROM trilha WHERE publicada = TRUE ORDER BY titulo;

-- inserir / atualizar / apagar
INSERT INTO trilha (titulo, descricao, nivel, publicada) VALUES ('X','Y','INICIANTE',FALSE);
UPDATE trilha SET publicada = TRUE WHERE id = 1;
DELETE FROM progresso_topico WHERE matricula_id = 9;   -- SEMPRE com WHERE!

-- juntar tabelas
SELECT u.nome, t.titulo
FROM matricula m
JOIN usuario u ON u.id = m.usuario_id
JOIN trilha  t ON t.id = m.trilha_id;

-- agregar
SELECT t.titulo, COUNT(*) AS alunos, AVG(p.horas_estudadas) AS media_horas
FROM matricula m
JOIN trilha t ON t.id = m.trilha_id
LEFT JOIN progresso_topico p ON p.matricula_id = m.id
GROUP BY t.titulo
HAVING COUNT(*) > 1;
```

### JOINs
- `INNER JOIN`: só quem tem par nas duas tabelas.
- `LEFT JOIN`: tudo da esquerda, mesmo sem par (vem `NULL`).

### Ordem lógica de execução
`FROM/JOIN → WHERE → GROUP BY → HAVING → SELECT → ORDER BY → LIMIT`.

## 4. Transações e ACID

Conjunto de operações "tudo ou nada".

| Letra | Propriedade |
|---|---|
| **A**tomicidade | tudo ou nada |
| **C**onsistência | respeita as regras/constraints |
| **I**solamento | transações concorrentes não se corrompem |
| **D**urabilidade | confirmado = persistido |

No Spring: `@Transactional` abre a transação no início do método e faz *commit* no fim, ou *rollback* se houver exceção não verificada.

## 5. JPA / Hibernate

**JPA** é a especificação; **Hibernate** é a implementação. Mapeia classes ↔ tabelas.

```java
@Entity @Table(name = "topico")
public class Topico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "trilha_id")
    private Trilha trilha;
}
```

### Conceitos-chave
- **Entity**: objeto com identidade (`@Id`).
- **EntityManager / Persistence Context**: "cache de 1º nível" que rastreia mudanças. Alterar uma entidade dentro de uma transação **grava sozinho** (dirty checking), por isso `TrilhaService.publicar` não chama `save`.
- **LAZY vs EAGER**: carregar relacionamentos só quando acessados (LAZY, preferível) ou sempre (EAGER).
- **cascade / orphanRemoval**: propagar operações ao filho (`Trilha → Topico`).

## 6. Armadilhas famosas

### 6.1 N+1 queries
Listar 50 trilhas e, para cada uma, acessar `topicos` dispara 1 + 50 consultas.
**Solução no projeto:** `@EntityGraph(attributePaths = "topicos")` em `TrilhaRepository` (ou `JOIN FETCH`).

### 6.2 LazyInitializationException
Acessar relacionamento LAZY fora da transação. Solução: carregar o que precisa na camada de serviço e **devolver DTOs** (por isso a API não expõe entidades).

### 6.3 `open-in-view`
Mantido `false` no projeto para forçar boas práticas e evitar consultas "escondidas" na camada web.

### 6.4 `ddl-auto=update` em produção
Perigoso. Use migrations (**Flyway**) e `ddl-auto=validate`.

## 7. Spring Data JPA

Basta declarar a interface:

```java
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);     // gerada pelo nome do método
    boolean existsByEmail(String email);
}
```
Consultas customizadas: `@Query("select ... ")` (JPQL).

## 8. Flyway: o banco versionado

```
db/migration/V1__schema.sql        ← cria tabelas
db/migration/V2__seed_trilhas.sql  ← dados iniciais
db/migration/V3__...               ← futuras alterações
```
Regra de ouro: **nunca altere uma migration já aplicada**; crie a próxima.

## 9. Onde ver no projeto

- Schema e constraints: `V1__schema.sql`
- Entidades: pacote `domain`
- N+1 resolvido: `Repositorios.TrilhaRepository`
- Dirty checking: `TrilhaService.publicar`
- Consulta agregada JPQL: `ProgressoRepository.totalHorasEstudadas`

## 10. Exercícios

1. Escreva SQL: alunos que concluíram alguma trilha (use `matricula.concluida_em IS NOT NULL`).
2. Liste trilhas sem nenhuma matrícula (`LEFT JOIN ... WHERE m.id IS NULL`).
3. Crie a migration `V3` adicionando a coluna `trilha.imagem_url`.
4. Reproduza N+1: remova o `@EntityGraph`, ligue `spring.jpa.show-sql=true` e conte as queries; depois corrija.
5. Explique por que `UNIQUE (usuario_id, trilha_id)` existe mesmo havendo a verificação em Java (concorrência!).
6. Use `EXPLAIN` no PostgreSQL para uma busca com e sem índice.

## Checklist

- [ ] Escrevo JOIN, GROUP BY e subconsultas
- [ ] Explico ACID e N+1
- [ ] Criei uma migration nova
