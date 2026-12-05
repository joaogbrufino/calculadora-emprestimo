# Análise de Mutantes

Três defeitos intencionais (mutantes) foram inseridos **manualmente e um por vez** em
`src/main/java/br/edu/biblioteca/CalculadoraEmprestimo.java`, na versão anterior à refatoração.
Após cada mutante, a suíte completa foi executada. Em seguida a alteração foi revertida com
`git checkout -- src/main/java/br/edu/biblioteca/CalculadoraEmprestimo.java`, e conferiu-se que a
suíte voltava a passar antes do próximo mutante.

- **Morto**: pelo menos um teste falhou, ou seja, a suíte detectou o defeito.
- **Sobrevivente**: todos os testes passaram, ou seja, o defeito não foi detectado.

## Resultados

| ID | Tipo de mutação | Método | Código original | Código mutante | Testes que falharam | Resultado |
|---|---|---|---|---|---|---|
| M1 | Operador relacional | `validarEmprestimo` | `if (total > limite)` | `if (total >= limite)` | 3 de 44: CT05, CT08, CT11 | **Morto** |
| M2 | Constante financeira | `calcularMulta` | `new BigDecimal("5.00")` | `new BigDecimal("5.50")` | 6 de 44: CT30, CT31, CT32 e CT37 (3 perfis) | **Morto** |
| M3 | Inversão de condição lógica | `validarEmprestimo` | `if (possuiPendencias)` | `if (!possuiPendencias)` | 16 de 44: CT01 a CT16 | **Morto** |

**Escore de mutação: 3 / 3 = 100%.**

### Por que cada mutante morreu

- **M1**: só é detectado por casos em que a soma fica **exatamente no limite** do perfil
  (3, 5 ou 10 livros). Foram os casos de **Análise do Valor Limite** CT05, CT08 e CT11 que o
  mataram. Testes só com valores "do meio" da partição deixariam esse mutante sobreviver.
- **M2**: os casos da faixa acima de 10 dias (CT30 a CT32) e o CT37 conferem o valor exato da
  multa em `BigDecimal`, então qualquer alteração na tarifa excedente muda o resultado.
- **M3**: a inversão aprova quem tem pendência e recusa quem não tem. Os casos de aprovação e
  de recusa por limite (CT01 a CT14) passam a receber `PendenciaFinanceiraException`, e os de
  bloqueio por pendência (CT15 e CT16) deixam de recebê-la.

## Ajustes na suíte

Nenhum mutante sobreviveu, portanto nenhum ajuste na suíte foi necessário.

## Observação: mutante equivalente

Também foi testada a troca de `multa.compareTo(new BigDecimal("150.00")) > 0` por `>= 0` no
teto da multa. Todos os 44 testes passaram, ou seja, o mutante **sobreviveu**. Ele é um **mutante
equivalente**: quando a multa vale exatamente R$ 150,00, as duas versões devolvem R$ 150,00. Como
o comportamento observável é idêntico, nenhum teste consegue matá-lo. Isso não indica falha da
suíte; é um limite conhecido da análise de mutação.

As evidências (prints da execução de cada mutante) estão no relatório técnico.
