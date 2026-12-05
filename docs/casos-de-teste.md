# Documentação dos Casos de Teste

Elaborada **somente a partir da especificação** (RF01 e RF02), antes da implementação,
aplicando **Partição de Equivalência (PE)** e **Análise do Valor Limite (BVA)**.

## Interface projetada

| Método | Entradas | Saída | Exceções |
|---|---|---|---|
| `int validarEmprestimo(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados, boolean possuiPendencias)` | perfil, livros já emprestados, livros solicitados, indicador de pendência | prazo de devolução em dias | `PendenciaFinanceiraException`, `LimiteEmprestimoExcedidoException` (subclasses de `RegraNegocioException`); `IllegalArgumentException` |
| `BigDecimal calcularMulta(int diasAtraso, PerfilUsuario perfil)` | dias de atraso, perfil | valor da multa (2 casas decimais) | `IllegalArgumentException` |
| `static PerfilUsuario PerfilUsuario.porCodigo(String codigo)` | código textual do perfil (ex.: vindo de tela ou banco) | perfil correspondente | `IllegalArgumentException` |

Regras de referência:

| Perfil | Limite simultâneo | Prazo |
|---|---|---|
| Graduação | 3 livros | 15 dias |
| Pós-Graduação | 5 livros | 30 dias |
| Professor | 10 livros | 45 dias |

Multa: 0–3 dias → R$ 0,00 · 4–10 dias → R$ 2,50 × dias · acima de 10 → R$ 25,00 + R$ 5,00 × (dias − 10) · teto de R$ 150,00.

Ponto exato do teto: 25 + 5 × (d − 10) = 150 ⇒ **d = 35 dias**.

> **Tipagem estática.** Como as quantidades são `int` e o indicador é `boolean`, classes como
> "valor não numérico" ou "texto no lugar de número" são eliminadas pelo compilador e não
> geram casos de teste. Um perfil **desconhecido** só pode surgir na conversão de texto para
> `PerfilUsuario`, por isso a especificação foi atendida com `PerfilUsuario.porCodigo(String)`.
> Na chamada direta dos métodos, o único perfil inválido possível é `null`.

---

## 1. Partição de Equivalência

### RF01: elegibilidade e prazo

| Entrada | Classe | ID | Descrição | Resultado esperado |
|---|---|---|---|---|
| perfil | Válida | CV01 | `GRADUACAO` | prazo 15 dias |
| perfil | Válida | CV02 | `POS_GRADUACAO` | prazo 30 dias |
| perfil | Válida | CV03 | `PROFESSOR` | prazo 45 dias |
| perfil | Inválida | CI01 | `null` | `IllegalArgumentException` |
| código do perfil | Válida | CV04 | nome de um perfil (sem diferenciar maiúsculas/minúsculas e espaços nas pontas) | perfil correspondente |
| código do perfil | Inválida | CI02 | código desconhecido (ex.: `"VISITANTE"`) | `IllegalArgumentException` |
| código do perfil | Inválida | CI03 | `null`, vazio ou só espaços | `IllegalArgumentException` |
| livrosEmprestados | Válida | CV05 | ≥ 0 | segue validação |
| livrosEmprestados | Inválida | CI04 | < 0 | `IllegalArgumentException` |
| livrosSolicitados | Válida | CV06 | ≥ 1 | segue validação |
| livrosSolicitados | Inválida | CI05 | ≤ 0 | `IllegalArgumentException` |
| possuiPendencias | Válida | CV07 | `false` | segue validação |
| possuiPendencias | Válida | CV08 | `true` | `PendenciaFinanceiraException` (recusa) |
| emprestados + solicitados | Válida | CV09 | soma ≤ limite do perfil | aprovado, retorna o prazo |
| emprestados + solicitados | Válida | CV10 | soma > limite do perfil | `LimiteEmprestimoExcedidoException` (recusa) |

> CV08 e CV10 são entradas **válidas** cujo resultado é a **recusa por regra de negócio**
> (`RegraNegocioException`). As classes CI são entradas **inválidas**, fora do domínio
> (`IllegalArgumentException`).

### RF02: multa por atraso

| Entrada | Classe | ID | Descrição | Resultado esperado |
|---|---|---|---|---|
| diasAtraso | Válida | CV11 | 0 ≤ d ≤ 3 (tolerância) | R$ 0,00 |
| diasAtraso | Válida | CV12 | 4 ≤ d ≤ 10 | R$ 2,50 × d |
| diasAtraso | Válida | CV13 | 11 ≤ d ≤ 34 | R$ 25,00 + R$ 5,00 × (d − 10) |
| diasAtraso | Válida | CV14 | d ≥ 35 | R$ 150,00 (teto) |
| diasAtraso | Inválida | CI06 | d < 0 | `IllegalArgumentException` |
| perfil | Válida | CV01–CV03 | qualquer perfil | a multa não varia por perfil |
| perfil | Inválida | CI01 | `null` | `IllegalArgumentException` |

---

## 2. Análise do Valor Limite (BVA)

### RF01: limites de livros por perfil (soma = emprestados + solicitados)

| Perfil | Limite − 1 | Limite (on point) | Limite + 1 (off point) |
|---|---|---|---|
| Graduação (3) | 2 → aprovado (15 d) | 3 → aprovado (15 d) | 4 → recusado |
| Pós-Graduação (5) | 4 → aprovado (30 d) | 5 → aprovado (30 d) | 6 → recusado |
| Professor (10) | 9 → aprovado (45 d) | 10 → aprovado (45 d) | 11 → recusado |

| Entrada | Fora da fronteira | Na fronteira | Extremo do tipo `int` |
|---|---|---|---|
| livrosEmprestados | −1 → `IllegalArgumentException` | 0 → válido | `Integer.MAX_VALUE` + 1 solicitado → recusado (a soma não pode estourar o `int`) |
| livrosSolicitados | 0 → `IllegalArgumentException` | 1 → válido | — |

### RF02: fronteiras de dias de atraso

| Dias | Fronteira | Multa esperada |
|---|---|---|
| −1 | abaixo do mínimo | `IllegalArgumentException` |
| 0 | início da tolerância | R$ 0,00 |
| 3 | fim da tolerância | R$ 0,00 |
| 4 | início da 1ª faixa | R$ 10,00 |
| 10 | fim da 1ª faixa | R$ 25,00 |
| 11 | início do excedente | R$ 30,00 |
| 34 | imediatamente antes do teto | R$ 145,00 |
| 35 | ponto exato do teto | R$ 150,00 |
| 36 | imediatamente após o teto | R$ 150,00 |
| `Integer.MAX_VALUE` | extremo do tipo `int` | R$ 150,00 |

---

## 3. Casos de teste derivados

Cada caso é implementado em `src/test/java` com o identificador no `@DisplayName`.

### RF01: `validarEmprestimo`

| CT | Classes / BVA | Entrada (perfil, emprestados, solicitados, pendências) | Esperado |
|---|---|---|---|
| CT01 | CV01, CV05, CV06, CV07, CV09 | GRADUACAO, 0, 1, false | 15 |
| CT02 | CV02 | POS_GRADUACAO, 0, 1, false | 30 |
| CT03 | CV03 | PROFESSOR, 0, 1, false | 45 |
| CT04 | BVA limite − 1 | GRADUACAO, 1, 1, false | 15 |
| CT05 | BVA limite | GRADUACAO, 2, 1, false | 15 |
| CT06 | BVA limite + 1 / CV10 | GRADUACAO, 3, 1, false | `LimiteEmprestimoExcedidoException` |
| CT07 | BVA limite − 1 | POS_GRADUACAO, 3, 1, false | 30 |
| CT08 | BVA limite | POS_GRADUACAO, 4, 1, false | 30 |
| CT09 | BVA limite + 1 | POS_GRADUACAO, 5, 1, false | `LimiteEmprestimoExcedidoException` |
| CT10 | BVA limite − 1 | PROFESSOR, 8, 1, false | 45 |
| CT11 | BVA limite | PROFESSOR, 9, 1, false | 45 |
| CT12 | BVA limite + 1 | PROFESSOR, 10, 1, false | `LimiteEmprestimoExcedidoException` |
| CT13 | CV10 (só a solicitação excede) | GRADUACAO, 0, 4, false | `LimiteEmprestimoExcedidoException` |
| CT14 | BVA extremo do `int` | PROFESSOR, `Integer.MAX_VALUE`, 1, false | `LimiteEmprestimoExcedidoException` |
| CT15 | CV08 | GRADUACAO, 0, 1, true | `PendenciaFinanceiraException` |
| CT16 | CV08 + CV10 (prioridade da pendência) | GRADUACAO, 3, 1, true | `PendenciaFinanceiraException` |
| CT17 | CI01 | null, 0, 1, false | `IllegalArgumentException` |
| CT18 | CI04 / BVA | GRADUACAO, −1, 1, false | `IllegalArgumentException` |
| CT19 | CI05 / BVA | GRADUACAO, 0, 0, false | `IllegalArgumentException` |
| CT20 | CI05 | GRADUACAO, 0, −1, false | `IllegalArgumentException` |

### Conversão de perfil: `PerfilUsuario.porCodigo`

| CT | Classes | Entrada | Esperado |
|---|---|---|---|
| CT21 | CV04 | `"GRADUACAO"`, `"pos_graduacao"`, `" Professor "` | perfil correspondente |
| CT22 | CI02 | `"VISITANTE"` | `IllegalArgumentException` |
| CT23 | CI03 | `null`, `""`, `"   "` | `IllegalArgumentException` |

### RF02: `calcularMulta`

| CT | Classes / BVA | Entrada (dias, perfil) | Esperado |
|---|---|---|---|
| CT24 | CI06 / BVA | −1, GRADUACAO | `IllegalArgumentException` |
| CT25 | CV11 / BVA | 0, GRADUACAO | R$ 0,00 |
| CT26 | CV11 / BVA | 3, GRADUACAO | R$ 0,00 |
| CT27 | CV12 / BVA | 4, GRADUACAO | R$ 10,00 |
| CT28 | CV12 (valor interno) | 7, GRADUACAO | R$ 17,50 |
| CT29 | CV12 / BVA | 10, GRADUACAO | R$ 25,00 |
| CT30 | CV13 / BVA | 11, POS_GRADUACAO | R$ 30,00 |
| CT31 | CV13 (valor interno) | 20, POS_GRADUACAO | R$ 75,00 |
| CT32 | CV13 / BVA | 34, POS_GRADUACAO | R$ 145,00 |
| CT33 | CV14 / BVA (teto exato) | 35, PROFESSOR | R$ 150,00 |
| CT34 | CV14 / BVA | 36, PROFESSOR | R$ 150,00 |
| CT35 | CV14 / extremo do `int` | `Integer.MAX_VALUE`, PROFESSOR | R$ 150,00 |
| CT36 | CI01 | 5, null | `IllegalArgumentException` |
| CT37 | CV01–CV03 | 20, cada perfil | R$ 75,00 para todos |
| CT38 | formato monetário | 7, PROFESSOR | `BigDecimal` com escala 2 |
