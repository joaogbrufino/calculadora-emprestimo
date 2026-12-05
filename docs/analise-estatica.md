# Análise Estática

O **código de produção e os testes** foram submetidos a duas ferramentas, configuradas no
`pom.xml` com as regras do projeto em `config/`:

- **PMD 7.7.0** (`maven-pmd-plugin` 3.26.0): boas práticas (inclusive de testes unitários),
  design, propensão a erros, estilo e documentação. A complexidade ciclomática é apontada a
  partir de **5** por método.
- **Checkstyle 10.20.1** (`maven-checkstyle-plugin` 3.6.0): nomenclatura, números mágicos,
  literais duplicados, complexidade ciclomática (máx. 5), tamanho de método (máx. 30 linhas)
  e Javadoc.

```bash
.\mvnw.cmd test-compile pmd:check checkstyle:check     # Windows
./mvnw test-compile pmd:check checkstyle:check         # Linux/macOS/Git Bash
```

## 1. Apontamentos iniciais (antes da refatoração)

Os prints da execução estão no relatório técnico.

| Ferramenta | Código de produção | Testes | Total |
|---|---|---|---|
| PMD | 12 | 22 | 34 |
| Checkstyle | 20 | 8 | 28 |
| **Total** | **32** | **30** | **62** |

### Código de produção (`src/main/java`)

| # | Ferramenta / regra | Local | Apontamento | Categoria |
|---|---|---|---|---|
| A1 | PMD e Checkstyle `CyclomaticComplexity` | `validarEmprestimo` | Complexidade 13 (PMD) / 8 (Checkstyle) | Complexidade |
| A2 | PMD e Checkstyle `CyclomaticComplexity` | `calcularMulta` | Complexidade 8 (PMD) / 6 (Checkstyle) | Complexidade |
| A3 | PMD `CyclomaticComplexity` | `PerfilUsuario.porCodigo` | Complexidade 7 (PMD) | Complexidade |
| A4 | Checkstyle `MethodLength` | `validarEmprestimo` | 35 linhas (máx. 30) | Tamanho de método |
| A5 | Checkstyle `MagicNumber` (9×) | `validarEmprestimo`, `calcularMulta` | Limites `3`, `5`, `10`, prazos `15`, `30`, `45` e fronteiras `3` e `10` | Números mágicos |
| A6 | PMD `AvoidLiteralsInIfCondition` (3×) | `validarEmprestimo`, `calcularMulta` | Literais `1`, `3` e `10` em condições `if` | Números mágicos |
| A7 | Checkstyle `MultipleStringLiterals` (2×) | `CalculadoraEmprestimo` | Mensagem de perfil inválido e `"150.00"` duplicados | Duplicação |
| A8 | PMD `CommentRequired` (6×) e Checkstyle `MissingJavadocMethod` (6×) | métodos e construtores públicos | Falta de Javadoc | Documentação |

Observações da revisão, que as ferramentas não acusam diretamente:

- **Cadeia `if / else if / else` por perfil:** um novo perfil exige alterar o método, o que
  viola o princípio Aberto/Fechado. Além disso, o `else` assume `PROFESSOR` implicitamente.
- **Regras de negócio espalhadas:** limites, prazos, tarifas e teto ficam como literais no meio
  da lógica, sem nome.
- **Validação de perfil duplicada** em `validarEmprestimo` e `calcularMulta`.

### Testes (`src/test/java`)

| # | Ferramenta / regra | Local | Apontamento | Categoria |
|---|---|---|---|---|
| T1 | PMD `UnitTestAssertionsShouldIncludeMessage` (13×) | as 3 classes de teste | Asserts sem mensagem explicativa | Legibilidade do teste |
| T2 | PMD `UseLocaleWithCaseConversions` (4×) | `ValidarEmprestimoTest`, `CalcularMultaTest` | `toLowerCase()` sem `Locale` (depende do idioma da máquina) | Propensão a erro |
| T3 | PMD `UnitTestContainsTooManyAsserts` (2×) | `ValidarEmprestimoTest` | Testes com 3 asserts (máx. 2) | Teste com mais de uma responsabilidade |
| T4 | PMD `TooManyMethods` | `ValidarEmprestimoTest` | Classe de teste com métodos demais | Design |
| T5 | PMD `CommentRequired` (2×) | campos `calculadora` | Falta de Javadoc | Documentação |
| T6 | Checkstyle `MagicNumber` (7×) | `ValidarEmprestimoTest`, `CalcularMultaTest` | Prazos `15`, `30`, `45` e dias `3`, `5`, `7`, `20` literais | Números mágicos |
| T7 | Checkstyle `MultipleStringLiterals` | `PerfilUsuarioTest` | `"VISITANTE"` duplicado | Duplicação |

## 2. Refatoração realizada

A refatoração foi feita em passos pequenos, rodando a suíte a cada mudança (etapa *Refactor* do
TDD). Não houve alteração em `pom.xml`, nas regras de `config/` nem nas regras de negócio, e
nenhum apontamento foi suprimido.

| Apontamentos | Correção aplicada |
|---|---|
| A1, A4 (complexidade e tamanho de `validarEmprestimo`) | *Extract Method*: `validarPerfil`, `validarMinimo` e `verificarLimite`; a cadeia `if / else if / else` por perfil foi substituída pelos dados do enum |
| A2 (complexidade de `calcularMulta`) | Faixas calculadas com `Math.min` / `Math.max` e teto aplicado com `BigDecimal.min` |
| A3 (complexidade de `porCodigo`) | Busca com `Arrays.stream(values()).filter(...).findFirst().orElseThrow(...)` |
| A5, A6 (números mágicos) | `PerfilUsuario(limiteLivros, prazoDias)` guarda limite e prazo de cada perfil; tolerância, faixa inicial, tarifas, teto, mínimos e casas decimais viraram constantes nomeadas |
| A7 (literais duplicados) | Mensagem de perfil inválido centralizada em `validarPerfil` e teto na constante `TETO_MULTA` |
| A8 (Javadoc) | Javadoc em métodos e construtores públicos (com `@param`, `@return` e `@throws`), constantes e campos do enum |
| T1 (asserts sem mensagem) | Mensagem explicativa em cada assert |
| T2 (`toLowerCase()` sem `Locale`) | `toLowerCase(Locale.ROOT)` |
| T3 (mais de 2 asserts) | O tipo base da exceção é verificado pela atribuição `RegraNegocioException erro = assertThrows(...)` |
| T4 (`TooManyMethods`) | `ValidarEmprestimoTest` organizado em classes `@Nested`: prazo, limite, pendência e entradas inválidas |
| T5 (Javadoc em campos de teste) | Comentários nos campos e constantes |
| T6, T7 (números mágicos e literal duplicado nos testes) | CT01–CT03 unidos em um `@ParameterizedTest` com os prazos no `@CsvSource`; constantes documentadas para os demais valores |

Os valores esperados continuam vindo da especificação, e não do código testado (nenhum teste usa
`getPrazoDias()` como oráculo). A suíte manteve as 44 execuções, cobrindo CT01 a CT38.

## 3. Comparativo antes × depois

| Métrica | Antes | Depois |
|---|---|---|
| Violações PMD (código / testes) | 34 (12 / 22) | **0** |
| Violações Checkstyle (código / testes) | 28 (20 / 8) | **0** |
| Complexidade de `validarEmprestimo` (Checkstyle / PMD) | 8 / 13 | **2 / 3** |
| Complexidade de `calcularMulta` (Checkstyle / PMD) | 6 / 8 | **2 / 2** |
| Complexidade de `porCodigo` (Checkstyle / PMD) | 5 / 7 | **3 / 4** |
| Testes passando | 44 / 44 | **44 / 44** |
| Cobertura de linhas | 100% (51/51) | **100% (55/55)** |
| Cobertura de ramos | 100% (32/32) | **100% (14/14)** |

A suíte de testes, sem nenhuma mudança de comportamento, foi a rede de segurança da refatoração.
A queda de 32 para 14 ramos mostra que a lógica ficou mais simples: decisões que eram `if / else`
passaram a ser dados (enum) e funções (`min` / `max`). Os prints do "antes" e do "depois" estão
no relatório técnico.
