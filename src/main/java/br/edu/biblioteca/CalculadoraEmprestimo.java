package br.edu.biblioteca;

/**
 * Gerencia a elegibilidade de empréstimos e o cálculo de multas por atraso.
 */
public class CalculadoraEmprestimo {

    public int validarEmprestimo(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados,
            boolean possuiPendencias) {
        int limite;
        int prazo;
        if (perfil == PerfilUsuario.GRADUACAO) {
            limite = 3;
            prazo = 15;
        } else if (perfil == PerfilUsuario.POS_GRADUACAO) {
            limite = 5;
            prazo = 30;
        } else {
            limite = 10;
            prazo = 45;
        }

        long total = (long) livrosEmprestados + livrosSolicitados;
        if (total > limite) {
            throw new LimiteEmprestimoExcedidoException(
                    "Empréstimo recusado: limite de " + limite + " livros excedido.");
        }
        return prazo;
    }
}
