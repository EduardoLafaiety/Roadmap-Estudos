# 03 - Programação Orientada a Objetos (POO)

**Objetivo:** modelar o mundo real em classes e objetos e aplicar os 4 pilares e o SOLID.

## 1. Classe e objeto

- **Classe**: molde (o desenho da casa).
- **Objeto**: instância concreta (a casa construída).

```java
public class Topico {
    private int ordem;          // estado (atributos)
    private String titulo;

    public Topico(int ordem, String titulo) { this.ordem = ordem; this.titulo = titulo; }

    public String getTitulo() { return titulo; }   // comportamento (métodos)
}
var t = new Topico(1, "Lógica");
```

## 2. Os 4 pilares

### 2.1 Encapsulamento
Esconder o estado e expor só operações seguras. Atributos `private`, mudança via métodos que **protegem as regras**.

> No projeto: `ProgressoTopico` não tem `setStatus`. Só `atualizar(...)`, que aplica RN04 e RN05. Assim, ninguém coloca o objeto em estado inválido.

### 2.2 Abstração
Mostrar o *essencial*, ocultar detalhes. Quem chama `trilha.publicar()` não precisa saber como a regra é verificada.

### 2.3 Herança
Reaproveitar e especializar (`é um`).

```java
class Animal { void falar() {} }
class Cachorro extends Animal { @Override void falar() { System.out.println("Au"); } }
```
> Cuidado: herança acopla. **Prefira composição** (`tem um`) quando possível.

### 2.4 Polimorfismo
Mesma chamada, comportamentos diferentes conforme o tipo real.

```java
List<Animal> bichos = List.of(new Cachorro(), new Gato());
bichos.forEach(Animal::falar);   // cada um fala do seu jeito
```

## 3. Interface x classe abstrata

| | Interface | Classe abstrata |
|---|---|---|
| Contrato | sim (o *quê*) | parcialmente |
| Estado | não | sim |
| Herança múltipla | pode implementar várias | só uma |
| Uso típico | desacoplar (`PasswordEncoder`) | reaproveitar código base |

No projeto: `PasswordEncoder` é interface; `BCryptPasswordEncoder` é uma implementação. Trocar o algoritmo não muda o `AuthService`.

## 4. Associações

- **Composição**: o todo controla a vida da parte. `Trilha` ↔ `Topico` (`cascade = ALL`, `orphanRemoval`).
- **Agregação**: parte existe sem o todo.
- Cardinalidades: 1-1, 1-N (`Trilha` 1—N `Topico`), N-N (resolvida por tabela associativa: `matricula`).

## 5. `equals`, `hashCode`, `toString`

Dois objetos "iguais" por valor precisam de `equals` e `hashCode` coerentes (essencial em `HashMap`/`HashSet`). **Records** geram tudo isso sozinhos.

## 6. SOLID

| Letra | Princípio | Exemplo no projeto |
|---|---|---|
| **S** | Uma classe, uma responsabilidade | `JwtService` só gera token; `AuthService` só autentica |
| **O** | Aberta para extensão, fechada para modificação | Novo tipo de evento = novo `record`, o ouvinte indica o caso |
| **L** | Subtipos substituem tipos base | Qualquer `PasswordEncoder` serve |
| **I** | Interfaces pequenas | Repositórios por agregado |
| **D** | Depender de abstrações | Serviços recebem interfaces `...Repository` por construtor |

## 7. Injeção de dependência (DI)

Em vez de `new UsuarioRepository()` dentro da classe, **pedimos** no construtor; o Spring entrega.

```java
public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, ...) { ... }
```
Vantagens: testes com dublês (mocks), baixo acoplamento, configuração central.

## 8. Imutabilidade e objetos de valor

Objetos que não mudam depois de criados são mais seguros (threads, cache). Records e `String` são exemplos.

## 9. Onde ver no projeto

- Encapsulamento e regras no domínio: `Trilha`, `ProgressoTopico`.
- Composição: `Trilha.adicionarTopico` (o construtor de `Topico` é *package-private*, só `Trilha` cria tópicos).
- DI: qualquer `*Service`.
- Polimorfismo: `EventoDominio` e seus records.

## 10. Exercícios

1. Modele `Biblioteca`, `Livro`, `Emprestimo` com regra: máximo 3 empréstimos por usuário.
2. Crie `interface Frete { double calcular(Pedido p); }` com 3 implementações e um `switch` ou mapa para escolher.
3. Refatore uma classe com getters/setters públicos para proteger invariantes.
4. Identifique qual princípio SOLID uma classe sua viola e corrija.
5. Reimplemente `Trilha.publicar` e escreva 2 testes unitários (com e sem tópicos).

## Checklist

- [ ] Explico os 4 pilares com exemplos próprios
- [ ] Prefiro composição à herança quando faz sentido
- [ ] Entendo injeção de dependência
