package br.edu.biblioteca;

/**
 * O usuário possui multa pendente ou livro em atraso.
 */
public class PendenciaFinanceiraException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public PendenciaFinanceiraException(String mensagem) {
        super(mensagem);
    }
}
