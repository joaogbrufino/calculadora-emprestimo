# CalculadoraEmprestimo

Trabalho final da disciplina **Testes Automatizados** (Engenharia de Software).

Componente de regras de negócio de um sistema de biblioteca universitária, responsável por:

- **RF01**: elegibilidade e prazo de empréstimo por perfil de usuário;
- **RF02**: cálculo de multa por atraso, com tolerância, faixas de cobrança e teto de R$ 150,00.

O desenvolvimento seguiu o ciclo **TDD** (Red → Green → Refactor), registrado no histórico Git
com mensagens no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/).

## Tecnologias

Java 17 · Maven (via Maven Wrapper) · JUnit 5 · JaCoCo · PMD · Checkstyle

## Requisitos

- JDK 17 ou superior (`java -version`)
- Não é preciso instalar o Maven: o wrapper (`mvnw` / `mvnw.cmd`) baixa a versão correta.

## Como executar

```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd clean verify

# Linux / macOS / Git Bash
./mvnw clean verify
```

O `verify` compila, executa a suíte de testes, gera o relatório de cobertura e **falha se a
cobertura de ramos ou de linhas ficar abaixo de 90%**.

| Saída | Onde fica |
|---|---|
| Resultado dos testes | terminal e `target/surefire-reports/` |
| Relatório de cobertura (linhas e ramos) | `target/site/jacoco/index.html` |

### Análise estática

```bash
.\mvnw.cmd test-compile pmd:check checkstyle:check     # Windows
./mvnw test-compile pmd:check checkstyle:check         # Linux/macOS/Git Bash
```

A análise cobre o código de produção **e os testes**. Os apontamentos aparecem no terminal (`PMD Failure` / `[WARN]`) e em `target/pmd.xml` e
`target/checkstyle-result.xml`. Regras em `config/pmd/regras-pmd.xml` e
`config/checkstyle/checkstyle.xml`.

## Estrutura

```
src/main/java/br/edu/biblioteca/
  CalculadoraEmprestimo.java      # RF01 e RF02
  PerfilUsuario.java              # perfis aceitos
  RegraNegocioException.java      # base das recusas por regra de negócio
  PendenciaFinanceiraException.java
  LimiteEmprestimoExcedidoException.java
src/test/java/br/edu/biblioteca/  # testes unitários (padrão AAA)
config/                           # regras do PMD e do Checkstyle
docs/                             # casos de teste, cobertura e análises
```
