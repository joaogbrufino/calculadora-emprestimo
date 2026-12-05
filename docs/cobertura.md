# Cobertura de Código

Ferramenta: **JaCoCo 0.8.12** (`jacoco-maven-plugin`), configurado no `pom.xml` para:

- gerar o relatório na fase `test` (`target/site/jacoco/index.html`);
- **reprovar o build** na fase `verify` se a cobertura de **ramos** ou de **linhas** ficar abaixo de 90%.

```bash
.\mvnw.cmd clean verify      # Windows
./mvnw clean verify          # Linux/macOS/Git Bash
```

## Resultado (após o último ciclo TDD)

| Classe | Instruções | Ramos (decisões) | Linhas |
|---|---|---|---|
| `CalculadoraEmprestimo` | 139/139 | 24/24 | 34/34 |
| `PerfilUsuario` | 65/65 | 8/8 | 11/11 |
| `RegraNegocioException` | 4/4 | — | 2/2 |
| `PendenciaFinanceiraException` | 4/4 | — | 2/2 |
| `LimiteEmprestimoExcedidoException` | 4/4 | — | 2/2 |
| **Total** | **216/216 (100%)** | **32/32 (100%)** | **51/51 (100%)** |

- Suíte: **44 execuções de teste passando** (38 casos documentados; vários são parametrizados).
- **Cobertura de instruções: 100%**, **de linhas: 100%**, **de ramos: 100%**.

Os prints da execução e do relatório `target/site/jacoco/index.html` estão no relatório técnico.

## Testes complementares

Nenhum ramo ficou sem execução. Como os casos foram derivados de Partição de Equivalência e
Análise do Valor Limite **antes** do código (TDD), cada decisão do código de produção já tinha
ao menos um caso para o lado verdadeiro e outro para o lado falso: perfis, validações de
entrada, pendência, limite, faixas de multa, teto e conversão de código de perfil. Por isso
não foi necessário criar testes complementares para atingir a meta de ≥ 90% de cobertura de
ramos.

## Após a refatoração

| Classe | Instruções | Ramos (decisões) | Linhas |
|---|---|---|---|
| `CalculadoraEmprestimo` | 126/126 | 10/10 | 32/32 |
| `PerfilUsuario` | 81/81 | 4/4 | 17/17 |
| `RegraNegocioException` | 4/4 | — | 2/2 |
| `PendenciaFinanceiraException` | 4/4 | — | 2/2 |
| `LimiteEmprestimoExcedidoException` | 4/4 | — | 2/2 |
| **Total** | **219/219 (100%)** | **14/14 (100%)** | **55/55 (100%)** |

A cobertura continuou em 100%. O total de ramos caiu de 32 para 14 porque parte das decisões
passou a ser dados do enum `PerfilUsuario` e chamadas a `Math.min` / `Math.max` /
`BigDecimal.min`, que a cobertura de ramos não enxerga. Por isso os testes de valor limite
continuam essenciais (ver `analise-mutacao.md`).
