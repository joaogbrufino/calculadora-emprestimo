package br.edu.biblioteca;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Gerencia a elegibilidade de empréstimos (RF01) e o cálculo de multas por atraso (RF02).
 */
public class CalculadoraEmprestimo {

    /** Menor quantidade válida de livros já emprestados. */
    private static final int MINIMO_LIVROS_EMPRESTADOS = 0;
    /** Menor quantidade válida de livros em uma solicitação. */
    private static final int MINIMO_LIVROS_SOLICITADOS = 1;
    /** Menor quantidade válida de dias de atraso. */
    private static final int MINIMO_DIAS_ATRASO = 0;
    /** Dias de atraso isentos de multa (tolerância). */
    private static final int DIAS_TOLERANCIA = 3;
    /** Dias cobrados com a tarifa inicial antes de começar a tarifa excedente. */
    private static final int DIAS_FAIXA_INICIAL = 10;
    /** Casas decimais dos valores monetários. */
    private static final int CASAS_DECIMAIS = 2;
    /** Tarifa diária dos primeiros 10 dias de atraso. */
    private static final BigDecimal VALOR_DIARIO_FAIXA_INICIAL = new BigDecimal("2.50");
    /** Tarifa diária de cada dia de atraso acima de 10. */
    private static final BigDecimal VALOR_DIARIO_EXCEDENTE = new BigDecimal("5.00");
    /** Valor máximo da multa. */
    private static final BigDecimal TETO_MULTA = new BigDecimal("150.00");
    /** Multa dentro da tolerância. */
    private static final BigDecimal MULTA_ISENTA = new BigDecimal("0.00");

    /**
     * Valida um novo empréstimo e informa o prazo de devolução.
     *
     * @param perfil perfil do usuário
     * @param livrosEmprestados livros que o usuário já tem emprestados
     * @param livrosSolicitados livros solicitados agora
     * @param possuiPendencias se o usuário tem multa pendente ou livro em atraso
     * @return prazo de devolução em dias
     * @throws IllegalArgumentException se o perfil for nulo ou as quantidades forem inválidas
     * @throws PendenciaFinanceiraException se o usuário tiver pendências
     * @throws LimiteEmprestimoExcedidoException se a soma de livros ultrapassar o limite do perfil
     */
    public int validarEmprestimo(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados,
            boolean possuiPendencias) {
        validarPerfil(perfil);
        validarMinimo(livrosEmprestados, MINIMO_LIVROS_EMPRESTADOS, "livros emprestados");
        validarMinimo(livrosSolicitados, MINIMO_LIVROS_SOLICITADOS, "livros solicitados");

        if (possuiPendencias) {
            throw new PendenciaFinanceiraException(
                    "Empréstimo recusado: usuário possui pendências financeiras ou atrasos.");
        }
        verificarLimite(perfil, livrosEmprestados, livrosSolicitados);
        return perfil.getPrazoDias();
    }

    /**
     * Calcula a multa por atraso, limitada ao teto de R$ 150,00.
     *
     * @param diasAtraso dias de atraso na devolução
     * @param perfil perfil do usuário
     * @return valor da multa com 2 casas decimais
     * @throws IllegalArgumentException se os dias forem negativos ou o perfil for nulo
     */
    public BigDecimal calcularMulta(int diasAtraso, PerfilUsuario perfil) {
        validarPerfil(perfil);
        validarMinimo(diasAtraso, MINIMO_DIAS_ATRASO, "dias de atraso");

        if (diasAtraso <= DIAS_TOLERANCIA) {
            return MULTA_ISENTA;
        }
        int diasFaixaInicial = Math.min(diasAtraso, DIAS_FAIXA_INICIAL);
        int diasExcedentes = Math.max(diasAtraso - DIAS_FAIXA_INICIAL, 0);
        BigDecimal multa = VALOR_DIARIO_FAIXA_INICIAL.multiply(BigDecimal.valueOf(diasFaixaInicial))
                .add(VALOR_DIARIO_EXCEDENTE.multiply(BigDecimal.valueOf(diasExcedentes)));
        return multa.min(TETO_MULTA).setScale(CASAS_DECIMAIS, RoundingMode.HALF_UP);
    }

    private static void verificarLimite(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados) {
        long totalLivros = (long) livrosEmprestados + livrosSolicitados;
        if (totalLivros > perfil.getLimiteLivros()) {
            throw new LimiteEmprestimoExcedidoException(
                    "Empréstimo recusado: limite de " + perfil.getLimiteLivros() + " livros excedido.");
        }
    }

    private static void validarPerfil(PerfilUsuario perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("Perfil de usuário nulo ou desconhecido.");
        }
    }

    private static void validarMinimo(int valor, int minimo, String descricao) {
        if (valor < minimo) {
            throw new IllegalArgumentException("Quantidade de " + descricao + " inválida.");
        }
    }
}
