package br.edu.biblioteca;

/**
 * O usuário possui multa pendente ou livro em atraso.
 */
public class PendenciaFinanceiraException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem que explica a recusa.
     *
     * @param mensagem motivo da recusa
     */
    public PendenciaFinanceiraException(String mensagem) {
        super(mensagem);
    }
}
