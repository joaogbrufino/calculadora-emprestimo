package br.edu.biblioteca;

/**
 * Gerencia a elegibilidade de empréstimos e o cálculo de multas por atraso.
 */
public class CalculadoraEmprestimo {

    public int validarEmprestimo(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados,
            boolean possuiPendencias) {
        if (perfil == PerfilUsuario.GRADUACAO) {
            return 15;
        }
        if (perfil == PerfilUsuario.POS_GRADUACAO) {
            return 30;
        }
        return 45;
    }
}
