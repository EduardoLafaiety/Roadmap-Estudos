# 11 - TypeScript

**Objetivo:** dominar o JavaScript tipado que o Angular usa.

## 1. JavaScript x TypeScript

TypeScript = JavaScript + **tipos verificados na compilação**. O navegador roda JS; o `tsc` (via Angular CLI) converte e acusa erros antes.

```ts
let nome: string = 'Ana';
nome = 5;   // ERRO de compilação
```

## 2. Tipos básicos

```ts
const idade: number = 30;
const ativo: boolean = true;
const tags: string[] = ['java', 'angular'];
const par: [string, number] = ['x', 1];        // tupla
let qualquer: unknown;                         // prefira unknown a any
```

## 3. Interfaces e tipos

```ts
export interface Trilha {
  id: number;
  titulo: string;
  nivel: 'INICIANTE' | 'INTERMEDIARIO' | 'AVANCADO';   // união de literais
  descricao?: string;                                   // opcional
}
type Status = 'NAO_INICIADO' | 'EM_ANDAMENTO' | 'CONCLUIDO';
```
No projeto: `frontend/src/app/core/models.ts` espelha os records Java.

## 4. Funções

```ts
function media(a: number, b: number): number { return (a + b) / 2; }
const dobro = (n: number) => n * 2;           // arrow function
```

## 5. Coleções funcionais (parecido com streams)

```ts
const horas = topicos.map(t => t.horasEstimadas).reduce((a, b) => a + b, 0);
const feitos = progresso.filter(p => p.status === 'CONCLUIDO');
const achado = trilhas.find(t => t.id === 3);          // pode ser undefined
```

## 6. Desestruturação, spread, template string

```ts
const { titulo, nivel } = trilha;
const nova = { ...trilha, titulo: 'Outro' };          // cópia imutável
const lista2 = [...lista, novoItem];
const msg = `Trilha ${titulo} (${nivel})`;
```
**Imutabilidade** é crucial no Angular com signals (`update(l => l.map(...))`).

## 7. `null` e `undefined`

```ts
const t = trilhas.find(x => x.id === 9);
console.log(t?.titulo ?? 'não achou');   // ?. optional chaining, ?? nullish coalescing
```
Ative `strict` no `tsconfig.json` (o Angular já ativa).

## 8. Classes, generics

```ts
class Pilha<T> {
  private itens: T[] = [];
  push(i: T) { this.itens.push(i); }
  pop(): T | undefined { return this.itens.pop(); }
}
```

## 9. Módulos

```ts
export class AuthService {}
import { AuthService } from './core/auth.service';
```

## 10. Assíncrono: Promise, async/await e Observable

```ts
const r = await fetch('/api/trilhas');           // Promise
const dados = await r.json();
```
O Angular usa **RxJS Observables** (`HttpClient`): fluxos que podem emitir vários valores e podem ser cancelados.

```ts
this.http.get<Trilha[]>('/api/trilhas').pipe(map(l => l.filter(t => t.publicada)))
  .subscribe(l => ...);
```

## 11. Onde ver no projeto

- Tipos: `core/models.ts`
- Generics em HTTP: `this.http.get<Trilha[]>(...)` em `core/api.service.ts`
- Imutabilidade: `meu-progresso.ts` (`matriculas.update(l => l.map(...))`)

## 12. Exercícios

1. Tipe um objeto `Aluno` e uma função que retorna o nome em maiúsculas.
2. Dada `Trilha[]`, retorne títulos das de nível `INICIANTE` ordenados.
3. Escreva `agruparPor<T>(lista: T[], chave: (t:T)=>string)` genérica.
4. Converta uma chamada com `.then` para `async/await`.
5. Por que `any` é perigoso? Substitua por `unknown` e trate.

## Checklist

- [ ] Uso interfaces e uniões
- [ ] Entendo `?.` e `??`
- [ ] Sei a diferença entre Promise e Observable
