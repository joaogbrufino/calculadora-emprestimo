package br.edu.biblioteca;

/**
 * A soma de livros emprestados e solicitados ultrapassa o limite do perfil.
 */
public class LimiteEmprestimoExcedidoException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public LimiteEmprestimoExcedidoException(String mensagem) {
        super(mensagem);
    }
}
