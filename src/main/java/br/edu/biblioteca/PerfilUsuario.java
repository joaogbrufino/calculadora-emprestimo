package br.edu.biblioteca;

import java.util.Arrays;
import java.util.Locale;

/**
 * Perfis de usuário aceitos pelo sistema, cada um com sua política de empréstimo.
 */
public enum PerfilUsuario {
    /** Aluno de graduação: até 3 livros por 15 dias. */
    GRADUACAO(3, 15),
    /** Aluno de pós-graduação: até 5 livros por 30 dias. */
    POS_GRADUACAO(5, 30),
    /** Professor: até 10 livros por 45 dias. */
    PROFESSOR(10, 45);

    /** Quantidade máxima de livros emprestados ao mesmo tempo. */
    private final int limiteLivros;
    /** Prazo de devolução, em dias. */
    private final int prazoDias;

    PerfilUsuario(int limiteLivros, int prazoDias) {
        this.limiteLivros = limiteLivros;
        this.prazoDias = prazoDias;
    }

    /**
     * Quantidade máxima de livros emprestados simultaneamente.
     *
     * @return limite de livros do perfil
     */
    public int getLimiteLivros() {
        return limiteLivros;
    }

    /**
     * Prazo de devolução concedido ao perfil.
     *
     * @return prazo em dias
     */
    public int getPrazoDias() {
        return prazoDias;
    }

    /**
     * Converte um código textual no perfil correspondente, ignorando maiúsculas/minúsculas e
     * espaços nas pontas.
     *
     * @param codigo código do perfil (ex.: "GRADUACAO")
     * @return perfil correspondente
     * @throws IllegalArgumentException se o código for nulo, em branco ou desconhecido
     */
    public static PerfilUsuario porCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Perfil de usuário nulo ou em branco.");
        }
        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(perfil -> perfil.name().equals(normalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Perfil de usuário desconhecido: " + codigo));
    }
}
