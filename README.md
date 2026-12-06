<div align="center">

<img src="https://www.unirv.edu.br/icones2023/logo_24.png" alt="Logo da UniRV – Universidade de Rio Verde" width="160">

# CalculadoraEmprestimo

**Regras de empréstimo e multas de uma biblioteca universitária, desenvolvidas com TDD**

Trabalho final de **Testes Automatizados** · Engenharia de Software · UniRV

<br>

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?style=for-the-badge&logo=junit5&logoColor=white)

![Testes](https://img.shields.io/badge/testes-44%20passando-brightgreen?style=flat-square)
![Cobertura de linhas](https://img.shields.io/badge/cobertura%20de%20linhas-100%25-brightgreen?style=flat-square)
![Cobertura de ramos](https://img.shields.io/badge/cobertura%20de%20ramos-100%25-brightgreen?style=flat-square)
![Escore de mutação](https://img.shields.io/badge/escore%20de%20muta%C3%A7%C3%A3o-3%2F3-brightgreen?style=flat-square)
![PMD](https://img.shields.io/badge/PMD-0%20viola%C3%A7%C3%B5es-brightgreen?style=flat-square)
![Checkstyle](https://img.shields.io/badge/Checkstyle-0%20viola%C3%A7%C3%B5es-brightgreen?style=flat-square)

![TDD](https://img.shields.io/badge/metodologia-TDD-blueviolet?style=flat-square)
![Conventional Commits](https://img.shields.io/badge/Conventional%20Commits-1.0.0-FE5196?style=flat-square&logo=conventionalcommits&logoColor=white)
![Último commit](https://img.shields.io/github/last-commit/joaogbrufino/calculadora-emprestimo?style=flat-square&label=%C3%BAltimo%20commit)

[Sobre](#sobre) · [Regras de negócio](#regras-de-negócio) · [Como executar](#como-executar) · [Qualidade](#qualidade) · [Estrutura](#estrutura) · [Documentação](#documentação)

</div>

---

## Sobre

O componente **`CalculadoraEmprestimo`** concentra as regras de negócio de empréstimo de uma
biblioteca universitária:

| Requisito | O que faz |
|---|---|
| **RF01** · `validarEmprestimo` | Decide se um empréstimo pode ser feito e informa o prazo de devolução |
| **RF02** · `calcularMulta` | Calcula a multa por atraso, com tolerância, duas faixas de cobrança e teto |

O projeto foi construído com **TDD** (Red → Green → Refactor), e cada etapa está registrada no
histórico de commits. Os casos de teste foram projetados por **Partição de Equivalência** e
**Análise do Valor Limite**. A suíte foi validada com **cobertura de código**, **análise de
mutantes** e **análise estática**.

## Regras de negócio

### RF01: elegibilidade e prazo

| Perfil | Limite de livros simultâneos | Prazo de devolução |
|---|:---:|:---:|
| Graduação | 3 | 15 dias |
| Pós-Graduação | 5 | 30 dias |
| Professor | 10 | 45 dias |

As verificações seguem esta ordem:

```mermaid
flowchart LR
    A[Pedido de empréstimo] --> B{Entradas válidas?}
    B -- não --> X[IllegalArgumentException]
    B -- sim --> C{Possui pendências?}
    C -- sim --> Y[PendenciaFinanceiraException]
    C -- não --> D{Emprestados + solicitados<br/>acima do limite?}
    D -- sim --> Z[LimiteEmprestimoExcedidoException]
    D -- não --> E[Retorna o prazo do perfil]
```

### RF02: multa por atraso

| Dias de atraso | Cobrança | Exemplo |
|---|---|---|
| 0 a 3 | Isento (tolerância) | 3 dias → R$ 0,00 |
| 4 a 10 | R$ 2,50 por dia, desde o 1º dia | 10 dias → R$ 25,00 |
| Acima de 10 | R$ 25,00 + R$ 5,00 por dia excedente | 20 dias → R$ 75,00 |
| Qualquer | **Teto de R$ 150,00**, atingido em 35 dias | 100 dias → R$ 150,00 |

> Dias negativos, perfil nulo ou desconhecido e quantidades inválidas lançam
> `IllegalArgumentException`.

## Como executar

**Pré-requisito:** JDK 17 ou superior. Não é preciso instalar o Maven: o projeto usa o Maven Wrapper.

```bash
git clone https://github.com/joaogbrufino/calculadora-emprestimo.git
cd calculadora-emprestimo
```

| Objetivo | Windows | Linux / macOS |
|---|---|---|
| Rodar testes e verificar cobertura (≥ 90%) | `.\mvnw.cmd clean verify` | `./mvnw clean verify` |
| Análise estática (PMD + Checkstyle) | `.\mvnw.cmd test-compile pmd:check checkstyle:check` | `./mvnw test-compile pmd:check checkstyle:check` |

O relatório de cobertura fica em `target/site/jacoco/index.html`.

## Qualidade

| Indicador | Resultado |
|---|---|
| Testes automatizados | **44 execuções** (38 casos, CT01–CT38), todas passando |
| Cobertura de linhas / ramos (JaCoCo) | **100% / 100%** |
| Análise de mutantes | **3 de 3 mutantes mortos** (+1 mutante equivalente documentado) |
| Análise estática (PMD + Checkstyle) | **62 → 0** apontamentos após a refatoração |
| Complexidade ciclomática de `validarEmprestimo` | **8 → 2** |

<details>
<summary><b>Técnicas de teste aplicadas</b></summary>

<br>

- **Partição de Equivalência:** 20 classes (14 válidas e 6 inválidas) para perfil, quantidades,
  pendências e dias de atraso.
- **Análise do Valor Limite:** limite − 1, limite e limite + 1 para cada perfil; 0, 3, 4, 10,
  11, 34, **35** e 36 dias; extremos do tipo `int` (`Integer.MAX_VALUE`).
- **Padrão AAA:** todo teste separa *Arrange*, *Act* e *Assert*.
- **Testes parametrizados:** `@ParameterizedTest` com `@CsvSource`, `@ValueSource` e
  `@EnumSource`.

</details>

<details>
<summary><b>Histórico TDD (Conventional Commits)</b></summary>

<br>

| Etapa | Commits |
|---|---|
| Configuração e projeto dos testes | `chore`, `docs(testes)` |
| 6 ciclos RED → GREEN | `test(...)` seguido de `feat(...)` |
| Cobertura | `docs(cobertura)` |
| Análise estática inicial | `build(qualidade)`, `docs(qualidade)` |
| Análise de mutantes | `docs(mutacao)` |
| Refatoração | `refactor(calculadora)`, `refactor(testes)`, `docs(qualidade)` |

</details>

## Estrutura

```
src/main/java/br/edu/biblioteca/
├── CalculadoraEmprestimo.java              # RF01 e RF02
├── PerfilUsuario.java                      # perfis com limite e prazo
├── RegraNegocioException.java              # base das recusas por regra de negócio
├── PendenciaFinanceiraException.java
└── LimiteEmprestimoExcedidoException.java
src/test/java/br/edu/biblioteca/            # testes unitários (JUnit 5, padrão AAA)
config/                                     # regras do PMD e do Checkstyle
docs/                                       # documentação técnica
```

## Documentação

| Documento | Conteúdo |
|---|---|
| [Casos de teste](docs/casos-de-teste.md) | Partição de Equivalência, Análise do Valor Limite e os 38 casos |
| [Cobertura](docs/cobertura.md) | Cobertura de instruções, linhas e ramos, antes e depois da refatoração |
| [Análise de mutantes](docs/analise-mutacao.md) | Mutantes inseridos, testes que falharam e mutante equivalente |
| [Análise estática](docs/analise-estatica.md) | Apontamentos iniciais, refatoração e comparativo |

## Autores

**João Guilherme Batista Rufino** · [@joaogbrufino](https://github.com/joaogbrufino)

**Felipy Chimango Tavares Dias**

<div align="center">

<br>

<sub>UniRV – Universidade de Rio Verde · Engenharia de Software · Testes Automatizados ·
Profª Vanessa Marques Alves da Silva Lima</sub>

</div>
