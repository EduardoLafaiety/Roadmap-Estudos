# 05 - Estruturas de Dados e Algoritmos (o essencial para o dia a dia)

**Objetivo:** escolher a coleção certa e entender custo (Big-O).

## 1. Big-O em 1 minuto

Descreve como o tempo cresce com o tamanho `n` dos dados.

| Notação | Nome | Exemplo |
|---|---|---|
| O(1) | constante | acessar `array[i]`, `HashMap.get` |
| O(log n) | logarítmico | busca binária, `TreeMap` |
| O(n) | linear | percorrer lista |
| O(n log n) | | ordenação eficiente |
| O(n²) | quadrático | dois laços aninhados |

## 2. Coleções Java

| Interface | Implementação | Característica | Quando usar |
|---|---|---|---|
| `List` | `ArrayList` | acesso por índice O(1), inserir no meio O(n) | padrão para listas |
| `List` | `LinkedList` | inserir/remover nas pontas O(1) | raro; prefira `ArrayDeque` |
| `Set` | `HashSet` | sem duplicados, O(1), sem ordem | unicidade |
| `Set` | `LinkedHashSet` / `TreeSet` | mantém inserção / ordenado | |
| `Map` | `HashMap` | chave→valor O(1) | cache, índices |
| `Map` | `TreeMap` | chaves ordenadas O(log n) | |
| `Queue/Deque` | `ArrayDeque` | fila/pilha | BFS, undo |
| `Queue` | `PriorityQueue` | menor/maior primeiro | agendadores |

```java
Map<Long, ProgressoTopico> porTopico = lista.stream()
    .collect(Collectors.toMap(p -> p.getTopico().getId(), Function.identity()));
```
Isso (em `MatriculaService`) transforma busca O(n) repetida em consulta O(1).

## 3. Algoritmos clássicos

### Busca binária (lista ordenada) - O(log n)
```java
int busca(int[] a, int alvo) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = (lo + hi) >>> 1;
        if (a[mid] == alvo) return mid;
        if (a[mid] < alvo) lo = mid + 1; else hi = mid - 1;
    }
    return -1;
}
```

### Ordenação
Entenda *bubble sort* (O(n²)) só para aprender; no dia a dia use `Collections.sort` / `list.sort(comparator)` (TimSort, O(n log n)).

### Recursão
Função que chama a si mesma, com **caso base**.
```java
long fatorial(int n) { return n <= 1 ? 1 : n * fatorial(n - 1); }
```
Cuidado com `StackOverflowError` em profundidade grande.

## 4. Estruturas não lineares

- **Árvore**: hierarquia (pastas, DOM do HTML, índices de banco B-Tree).
- **Grafo**: redes (amizades, mapas). Percursos: BFS (camadas) e DFS (profundidade).
- **Hash**: base de `HashMap`; qualidade do `hashCode` importa.

## 5. Problemas reais ↔ estruturas

| Problema | Estrutura |
|---|---|
| "Esse e-mail já existe?" | `Set` ou índice `UNIQUE` (B-Tree) no banco |
| Fila de e-mails a enviar | `Queue` / broker (RabbitMQ, SQS) |
| Cache de trilhas | `Map` com expiração |
| Ranking de alunos | `PriorityQueue` ou `ORDER BY ... LIMIT` |

## 6. Onde ver no projeto

- `Map` por tópico em `MatriculaService.atualizarProgresso`.
- Índices e unique constraints em `V1__schema.sql` (estrutura de dados no banco!).

## 7. Exercícios

1. Remova duplicados de uma lista preservando a ordem (`LinkedHashSet`).
2. Conte palavras de um texto com `Map<String,Integer>`.
3. Implemente busca binária e teste com listas de tamanho 0, 1 e par/ímpar.
4. Inverta uma lista com `ArrayDeque` como pilha.
5. Dada uma lista de tópicos, ache pares cuja soma de horas seja 20 em O(n) usando `Set`.
6. Explique por que `WHERE email = ?` fica rápido com índice e lento sem ele.

## Checklist

- [ ] Sei escolher `List`, `Set` ou `Map`
- [ ] Reconheço O(n) vs O(n²)
- [ ] Implementei busca binária sozinho
