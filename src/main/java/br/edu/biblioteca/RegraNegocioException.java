package br.edu.biblioteca;

/**
 * Violação de uma regra de negócio da biblioteca (empréstimo recusado).
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com a mensagem que explica a recusa.
     *
     * @param mensagem motivo da recusa
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
