# 02 - Java Essencial

**Objetivo:** escrever e executar programas Java com tipos, controle de fluxo, métodos, arrays, strings e exceções.

## 1. Como o Java funciona

```
Hello.java --javac--> Hello.class (bytecode) --JVM--> executa em qualquer SO
```

- **JDK**: kit de desenvolvimento (compilador + ferramentas). **JRE/JVM**: executa o bytecode.
- "Escreva uma vez, rode em qualquer lugar" - a JVM abstrai o sistema operacional.
- Java é **tipado estaticamente**: o compilador acusa erros de tipo antes de rodar.

## 2. Primeiro programa

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Olá, mundo!");
    }
}
```

Rodar sem compilar à mão (Java 11+): `java Hello.java`.

## 3. Tipos

| Primitivo | Exemplo | Observação |
|---|---|---|
| `int` / `long` | `42`, `42L` | inteiros (32/64 bits) |
| `double` | `3.14` | decimal binário (impreciso para dinheiro) |
| `boolean` | `true` | |
| `char` | `'A'` | |

Referências: `String`, arrays, classes. **`String` é imutável**.

```java
var nome = "Ana";           // var: o compilador infere o tipo (String)
int idade = 30;
String s = "a" + 1;         // concatenação
```

> Dinheiro: use `BigDecimal` ou centavos em `long`. `0.1 + 0.2 != 0.3` em `double`.

## 4. Controle de fluxo

```java
if (nota >= 7) { ... } else if (nota >= 5) { ... } else { ... }

for (int i = 0; i < 5; i++) { ... }
for (String n : nomes) { ... }          // for-each
while (condicao) { ... }

String r = switch (dia) {               // switch expression (Java 14+)
    case 1, 7 -> "fim de semana";
    default   -> "útil";
};
```

## 5. Métodos

```java
static int soma(int a, int b) { return a + b; }
```

Assinatura = nome + parâmetros. **Sobrecarga**: mesmo nome, parâmetros diferentes.

## 6. Arrays e String

```java
int[] n = {3, 1, 2};
System.out.println(n.length);
Arrays.sort(n);

String t = "  Java  ";
t.trim().toUpperCase().contains("JA");  // true
String.join(", ", "a", "b");
"x=%d".formatted(5);
```

Compare textos com `.equals()`, **nunca** com `==` (compara referência).

## 7. Exceções

Erro em tempo de execução que interrompe o fluxo se não tratado.

```java
try {
    int x = Integer.parseInt("abc");
} catch (NumberFormatException e) {
    System.out.println("Número inválido");
} finally {
    // sempre executa (fechar recursos)
}
```

- **Checked** (`IOException`): o compilador obriga tratar/declarar.
- **Unchecked** (`RuntimeException`): erros de programação ou regra; o Spring usa muito (ver `RegraDeNegocioException`).
- Lance exceções com mensagem útil; **nunca engula** (`catch` vazio).

## 8. Pacotes, imports e Maven

- `package br.com.roadmap.domain;` organiza classes como pastas.
- Maven lê o `pom.xml`, baixa dependências do Maven Central e compila. Comandos: `mvn compile`, `mvn test`, `mvn package`.

## 9. Onde ver no projeto

- `RoadmapApplication.main` é o ponto de entrada.
- `RegraDeNegocioException` e `TratadorDeErros` mostram exceções de negócio.
- `switch` em `RelatorioService.meuProgressoMarkdown`.

## 10. Exercícios

1. Calculadora no console (`Scanner`) com `+ - * /` e tratamento de divisão por zero.
2. Leia 5 notas, mostre média, maior e menor.
3. Verifique se um CPF tem 11 dígitos numéricos (sem validar o dígito verificador).
4. Conte a frequência de cada letra em uma string.
5. Crie `Conta` com saldo e métodos `depositar`/`sacar` que lançam exceção se o saldo for insuficiente.

## Checklist

- [ ] Compilo e rodo um `.java`
- [ ] Sei por que `equals` e não `==`
- [ ] Diferencio checked e unchecked
