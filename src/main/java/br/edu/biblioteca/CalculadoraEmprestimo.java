package br.edu.biblioteca;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Gerencia a elegibilidade de empréstimos e o cálculo de multas por atraso.
 */
public class CalculadoraEmprestimo {

    public int validarEmprestimo(PerfilUsuario perfil, int livrosEmprestados, int livrosSolicitados,
            boolean possuiPendencias) {
        if (perfil == null) {
            throw new IllegalArgumentException("Perfil de usuário nulo ou desconhecido.");
        }
        if (livrosEmprestados < 0) {
            throw new IllegalArgumentException("Quantidade de livros emprestados inválida.");
        }
        if (livrosSolicitados < 1) {
            throw new IllegalArgumentException("Quantidade de livros solicitados inválida.");
        }
        if (possuiPendencias) {
            throw new PendenciaFinanceiraException(
                    "Empréstimo recusado: usuário possui pendências financeiras ou atrasos.");
        }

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

    public BigDecimal calcularMulta(int diasAtraso, PerfilUsuario perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("Perfil de usuário nulo ou desconhecido.");
        }
        if (diasAtraso < 0) {
            throw new IllegalArgumentException("Quantidade de dias de atraso inválida.");
        }

        if (diasAtraso <= 3) {
            return new BigDecimal("0.00");
        }
        return new BigDecimal("2.50").multiply(BigDecimal.valueOf(diasAtraso)).setScale(2, RoundingMode.HALF_UP);
    }
}
