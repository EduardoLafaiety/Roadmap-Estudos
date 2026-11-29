# 09 - Testes de Software

**Objetivo:** ter confiança para mudar o código sem medo.

## 1. Por que testar?

- Provar que as regras de negócio funcionam (e **continuam** funcionando).
- Permitir refatoração segura.
- Documentar o comportamento esperado.
- Pegar bugs barato: custo cresce muito quanto mais tarde o bug é achado.

## 2. A pirâmide de testes

```
        /\        poucos   E2E / UI (lentos, frágeis)
       /  \
      /----\      alguns   integração (Spring + banco + HTTP)
     /      \
    /--------\    muitos   unitários (rápidos, isolados)
```

| Tipo | O que testa | Velocidade | No projeto |
|---|---|---|---|
| Unitário | uma classe isolada | ms | `Trilha.publicar`, `adicionarTopico` |
| Integração | camadas juntas | segundos | `FluxoCompletoTest` (MockMvc + H2 + Flyway) |
| E2E | sistema todo no navegador | lento | (backlog: Playwright) |

## 3. Anatomia de um bom teste (AAA)

```java
@Test
void trilhaSemTopicoNaoPodeSerPublicada() {
    // Arrange - prepara
    var trilha = new Trilha("T", "D", Nivel.INICIANTE);
    // Act + Assert - age e verifica
    assertThrows(RegraDeNegocioException.class, trilha::publicar);
}
```
Nome diz **o comportamento**, não o método. Um teste, uma razão para falhar.

## 4. Ferramentas

- **JUnit 5**: executa testes (`@Test`).
- **AssertJ**: verificações legíveis: `assertThat(lista).extracting("ordem").containsExactly(1, 2)`.
- **Mockito**: dublês (mocks) de dependências.
- **MockMvc**: simula requisições HTTP sem subir servidor.
- **Spring Security Test**: usuários/papéis simulados.
- **Testcontainers**: sobe um PostgreSQL real em Docker nos testes (evolução recomendada).

## 5. Mocks, stubs, fakes

- **Stub**: devolve resposta pronta.
- **Mock**: também verifica interações (`verify(repo).save(x)`).
- **Fake**: implementação simplificada (H2 como banco fake).
- Abuso de mocks gera testes acoplados à implementação. Prefira testar **comportamento**.

## 6. TDD (Test-Driven Development)

Ciclo **Red → Green → Refactor**:
1. Escreva um teste que falha.
2. Faça o mínimo para passar.
3. Refatore mantendo verde.

## 7. Cobertura

Percentual de linhas executadas pelos testes. 100% não garante qualidade; 0% garante risco. Foque em regras de negócio e caminhos de erro.

## 8. Rodando

```powershell
cd backend
.\mvnw.cmd test                 # tudo
.\mvnw.cmd test -Dtest=FluxoCompletoTest#trilhaSemTopicoNaoPodeSerPublicada
```
Relatórios: `backend/target/surefire-reports/`.

## 9. Testes do frontend

`ng test` (Vitest/Karma conforme a versão do CLI). Teste serviços e lógica; para componentes teste o que o usuário vê, não detalhes internos.

## 10. Exercícios

1. Escreva testes para RN04, RN05, RN08 e RN09 (ver `docs/01-regras-de-negocio.md`).
2. Quebre RN07 de propósito (comente o `if`) e veja qual teste falha.
3. Adicione teste para `GET /api/relatorios/geral.md` com `@WithMockUser(roles = "ADMIN")`.
4. Troque H2 por Testcontainers/PostgreSQL.
5. Meça cobertura com JaCoCo e identifique o que falta cobrir.

## Checklist

- [ ] Sei a pirâmide de testes
- [ ] Escrevo testes no padrão AAA
- [ ] Escrevi ao menos 5 testes novos
