# 01 - Lógica de Programação

**Objetivo:** pensar como um programador: decompor problemas em passos exatos.

## 1. O que é um programa?

Uma sequência de instruções que recebe **entrada**, **processa** e produz **saída**. O computador faz *exatamente* o que mandamos, nem mais nem menos.

```
ENTRADA  ->  PROCESSAMENTO  ->  SAÍDA
(nota1, nota2) -> (média)   -> "Aprovado"
```

## 2. Algoritmo

Receita passo a passo, sem ambiguidade. Exemplo: "trocar uma lâmpada":

1. Desligue o interruptor.
2. Enquanto a lâmpada estiver quente, espere.
3. Se a lâmpada estiver queimada: troque; senão: verifique a fiação.

Em **pseudocódigo**:

```
início
  ler nota1, nota2
  media <- (nota1 + nota2) / 2
  se media >= 7 então escrever "Aprovado"
  senão escrever "Reprovado"
fim
```

## 3. Variáveis e tipos

Variável é uma "caixa" nomeada na memória. Tipos básicos:

| Tipo | Exemplo | Uso |
|---|---|---|
| Inteiro | `42` | contagem |
| Decimal | `3.14` | medidas (para dinheiro use `BigDecimal`, não decimal binário) |
| Texto | `"Ana"` | nomes |
| Lógico | `true/false` | decisões |

## 4. Operadores

- Aritméticos: `+ - * / %` (o `%` é o **resto**: `7 % 2 = 1`, ótimo para saber se é par).
- Comparação: `== != < > <= >=`
- Lógicos: `&&` (E), `||` (OU), `!` (NÃO).

Tabela-verdade do E: só é verdadeiro se **ambos** forem verdadeiros.

## 5. Estruturas de controle

### Decisão (`se / senão`)
```
se idade >= 18 então "maior" senão "menor"
```

### Repetição
- **Para** (sei quantas vezes): `para i de 1 até 10`.
- **Enquanto** (repito até uma condição mudar).

```
soma <- 0
para i de 1 até 5:
   soma <- soma + i
escrever soma    // 15
```

> **Armadilha clássica:** laço infinito (a condição nunca muda). Pergunte sempre: "o que faz este laço terminar?"

## 6. Funções (reaproveitar lógica)

Bloco nomeado que recebe parâmetros e devolve um resultado.

```
função media(a, b): retorna (a + b) / 2
```

Benefícios: não repetir código (DRY), testar isolado, dar nome às ideias.

## 7. Listas (coleções) e percorrer

```
nomes <- ["Ana", "Bia", "Caio"]
para cada nome em nomes: escrever nome
```

Operações comuns: buscar, filtrar, somar, achar máximo/mínimo, ordenar.

## 8. Método para resolver qualquer problema

1. **Entenda**: reescreva o enunciado com suas palavras; dê exemplos de entrada/saída.
2. **Divida**: quebre em subproblemas.
3. **Planeje**: pseudocódigo ou fluxograma.
4. **Execute à mão** ("teste de mesa") com um exemplo.
5. **Codifique** e **teste** com casos normais *e* extremos (zero, vazio, negativo).

### Teste de mesa - exemplo

Somar números pares de 1 a 6:

| i | i é par? | soma |
|---|---|---|
| 1 | não | 0 |
| 2 | sim | 2 |
| 3 | não | 2 |
| 4 | sim | 6 |
| 5 | não | 6 |
| 6 | sim | 12 |

## 9. Onde ver no projeto

- Decisão e comparação: `ProgressoTopico.atualizar` (ifs de RN04/RN05).
- Repetição sobre lista: `MatriculaService.montar` percorre os tópicos.
- Cálculo de percentual: `feitos / itens.size() * 100`.

## 10. Exercícios

1. Leia um número e diga se é par ou ímpar.
2. Some os números de 1 a 100.
3. Dado um array, ache o maior valor (sem ordenar).
4. Conte quantas vogais há em uma frase.
5. FizzBuzz: de 1 a 100, escreva "Fizz" nos múltiplos de 3, "Buzz" nos de 5, "FizzBuzz" nos de ambos.
6. Verifique se uma palavra é palíndromo.
7. Calcule o fatorial de *n* (primeiro com laço, depois com recursão).
8. Dado o percentual `feitos/total`, escreva em pseudocódigo o cálculo do progresso da trilha, tratando `total = 0`.

## Checklist

- [ ] Sei explicar entrada, processamento e saída
- [ ] Faço teste de mesa
- [ ] Resolvi os exercícios 1 a 6 sem consultar
