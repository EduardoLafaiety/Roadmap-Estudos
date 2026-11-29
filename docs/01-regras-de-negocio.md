# 01 - Regras de Negócio

> **O que é "regra de negócio"?** É a regra do *mundo real* que o software precisa respeitar, independente de tecnologia. Exemplo: "um aluno não pode se matricular duas vezes na mesma trilha". Ela existe mesmo se o sistema fosse feito em papel. É o coração de qualquer sistema: framework e banco mudam, a regra permanece.

## 1. O problema que o sistema resolve

Quem estuda sozinho costuma se perder: não sabe a ordem certa, não mede o progresso e desiste. O **RoadMap Estudos** organiza o aprendizado em **trilhas** (roteiros) compostas por **tópicos** em ordem, e acompanha o **progresso** de cada aluno.

## 2. Atores

| Ator | Descrição | O que pode fazer |
|---|---|---|
| Visitante | Não logado | Ver trilhas publicadas e seus tópicos |
| Aluno (`ALUNO`) | Cadastrado | Matricular-se, registrar progresso, ver seus relatórios |
| Administrador (`ADMIN`) | Equipe | Criar/publicar trilhas, adicionar tópicos, ver relatório geral |

## 3. Glossário do domínio (linguagem ubíqua)

| Termo | Significado |
|---|---|
| Trilha | Roteiro de estudo com tópicos em ordem |
| Tópico | Uma etapa da trilha, com horas estimadas |
| Matrícula | Vínculo de um aluno com uma trilha |
| Progresso | Status e horas do aluno em cada tópico |
| Publicada | Trilha visível e disponível para matrícula |

## 4. Regras

| ID | Regra | Onde é aplicada no código | HTTP em caso de violação |
|---|---|---|---|
| RN01 | O e-mail do usuário é único | `AuthService.registrar` + `UNIQUE` no banco | 422 |
| RN02 | Tópicos têm ordem sequencial (1, 2, 3...). Novo tópico entra no final | `Trilha.adicionarTopico` + `UNIQUE(trilha_id, ordem)` | - |
| RN03 | Um aluno só tem uma matrícula por trilha | `MatriculaService.matricular` + `UNIQUE(usuario_id, trilha_id)` | 422 |
| RN04 | Horas estudadas não podem ser negativas | `ProgressoTopico.atualizar` + `@Min(0)` no DTO | 422 / 400 |
| RN05 | Tópico CONCLUÍDO não pode ser reaberto | `ProgressoTopico.atualizar` | 422 |
| RN06 | Trilha só pode ser publicada com ao menos 1 tópico | `Trilha.publicar` | 422 |
| RN07 | Só se inicia/conclui o tópico *n* se o *n-1* estiver CONCLUÍDO | `MatriculaService.atualizarProgresso` | 422 |
| RN08 | Só é possível se matricular em trilha publicada | `MatriculaService.matricular` | 422 |
| RN09 | A matrícula é concluída quando todos os tópicos estão CONCLUÍDOS; isso dispara o evento `TrilhaConcluida` (certificado) | `MatriculaService.atualizarProgresso` | - |

### Cálculos

- **Percentual da trilha** = `tópicos concluídos / total de tópicos × 100` (arredondado).
- **Taxa de conclusão (relatório)** = `matrículas concluídas / total de matrículas × 100`.
- **Horas da trilha** = soma das `horasEstimadas` dos tópicos.

## 5. Máquina de estados do tópico

```
NAO_INICIADO ──► EM_ANDAMENTO ──► CONCLUIDO
                      ▲  │             │
                      └──┘             ✗ (não volta - RN05)
```

## 6. Por que as regras ficam no *domínio* e no *serviço*, e não no controller?

- **Entidade** guarda regras que dependem só dela mesma (`Trilha.publicar`).
- **Serviço** orquestra regras que envolvem vários objetos (`MatriculaService` consulta progresso anterior).
- **Controller** só traduz HTTP. Se a regra estivesse nele, outra interface (fila, CLI) teria que duplicá-la.
- **Banco** (constraints `UNIQUE`) é a *última barreira*: mesmo que o código falhe, dados inválidos não entram. Isso se chama **defesa em profundidade**.

## 7. Como validar cada regra (rastreabilidade)

Os testes em `backend/src/test/java/br/com/roadmap/FluxoCompletoTest.java` cobrem RN01, RN02, RN03, RN06 e RN07. **Exercício**: escreva testes para RN04, RN05, RN08 e RN09.

## 8. Ideias de evolução (backlog)

- Certificado em PDF ao concluir uma trilha (RN09).
- Metas semanais de horas e lembretes por e-mail.
- Pré-requisitos entre trilhas.
- Avaliações (quiz) por tópico.
