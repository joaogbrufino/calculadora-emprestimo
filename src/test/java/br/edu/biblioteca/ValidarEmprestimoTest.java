package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RF01 — Elegibilidade e Prazo de Empréstimo. Casos documentados em docs/casos-de-teste.md.
 * Cada teste segue o padrão AAA (Arrange, Act, Assert).
 */
@DisplayName("RF01 - validarEmprestimo")
class ValidarEmprestimoTest {

    private CalculadoraEmprestimo calculadora;

    @BeforeEach
    void criarCalculadora() {
        calculadora = new CalculadoraEmprestimo();
    }

    // ---------------------------------------------------------------------
    // Prazo de devolução por perfil (CV01, CV02, CV03)
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("CT01 - Graduação dentro do limite recebe prazo de 15 dias")
    void graduacaoDentroDoLimiteRecebePrazoDe15Dias() {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.GRADUACAO;
        int livrosEmprestados = 0;
        int livrosSolicitados = 1;
        boolean possuiPendencias = false;

        // Act
        int prazo = calculadora.validarEmprestimo(perfil, livrosEmprestados, livrosSolicitados, possuiPendencias);

        // Assert
        assertEquals(15, prazo);
    }

    @Test
    @DisplayName("CT02 - Pós-Graduação dentro do limite recebe prazo de 30 dias")
    void posGraduacaoDentroDoLimiteRecebePrazoDe30Dias() {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.POS_GRADUACAO;

        // Act
        int prazo = calculadora.validarEmprestimo(perfil, 0, 1, false);

        // Assert
        assertEquals(30, prazo);
    }

    @Test
    @DisplayName("CT03 - Professor dentro do limite recebe prazo de 45 dias")
    void professorDentroDoLimiteRecebePrazoDe45Dias() {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.PROFESSOR;

        // Act
        int prazo = calculadora.validarEmprestimo(perfil, 0, 1, false);

        // Assert
        assertEquals(45, prazo);
    }
}
