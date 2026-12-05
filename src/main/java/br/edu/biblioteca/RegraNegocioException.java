package br.edu.biblioteca;

/**
 * Violação de uma regra de negócio da biblioteca (empréstimo recusado).
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
