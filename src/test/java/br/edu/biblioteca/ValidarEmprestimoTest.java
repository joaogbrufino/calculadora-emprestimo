package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    // ---------------------------------------------------------------------
    // Bloqueio por limite: Análise do Valor Limite (limite - 1, limite, limite + 1)
    // ---------------------------------------------------------------------

    @ParameterizedTest(name = "{0} - {1}: {2} emprestado(s) + 1 solicitado = aprovado, prazo {3} dias")
    @CsvSource({
        "CT04, GRADUACAO,     1, 15",
        "CT05, GRADUACAO,     2, 15",
        "CT07, POS_GRADUACAO, 3, 30",
        "CT08, POS_GRADUACAO, 4, 30",
        "CT10, PROFESSOR,     8, 45",
        "CT11, PROFESSOR,     9, 45"
    })
    @DisplayName("CT04/05/07/08/10/11 - Soma até o limite do perfil aprova o empréstimo")
    void somaAteOLimiteDoPerfilAprovaEmprestimo(String caso, PerfilUsuario perfil, int livrosEmprestados,
            int prazoEsperado) {
        // Arrange
        int livrosSolicitados = 1;

        // Act
        int prazo = calculadora.validarEmprestimo(perfil, livrosEmprestados, livrosSolicitados, false);

        // Assert
        assertEquals(prazoEsperado, prazo, caso);
    }

    @ParameterizedTest(name = "{0} - {1}: {2} emprestado(s) + {3} solicitado(s) = recusado")
    @CsvSource({
        "CT06, GRADUACAO,     3,  1",
        "CT09, POS_GRADUACAO, 5,  1",
        "CT12, PROFESSOR,     10, 1",
        "CT13, GRADUACAO,     0,  4"
    })
    @DisplayName("CT06/09/12/13 - Soma acima do limite do perfil recusa o empréstimo")
    void somaAcimaDoLimiteDoPerfilRecusaEmprestimo(String caso, PerfilUsuario perfil, int livrosEmprestados,
            int livrosSolicitados) {
        // Arrange
        boolean possuiPendencias = false;

        // Act
        LimiteEmprestimoExcedidoException erro = assertThrows(LimiteEmprestimoExcedidoException.class,
                () -> calculadora.validarEmprestimo(perfil, livrosEmprestados, livrosSolicitados, possuiPendencias));

        // Assert
        assertInstanceOf(RegraNegocioException.class, erro, caso);
        assertTrue(erro.getMessage().toLowerCase().contains("limite"), caso);
    }

    @Test
    @DisplayName("CT14 - Extremo do int: Integer.MAX_VALUE emprestados + 1 é recusado (sem estouro da soma)")
    void somaNoExtremoDoIntNaoEstouraERecusaEmprestimo() {
        // Arrange
        int livrosEmprestados = Integer.MAX_VALUE;
        int livrosSolicitados = 1;

        // Act + Assert
        assertThrows(LimiteEmprestimoExcedidoException.class,
                () -> calculadora.validarEmprestimo(PerfilUsuario.PROFESSOR, livrosEmprestados, livrosSolicitados,
                        false));
    }

    // ---------------------------------------------------------------------
    // Bloqueio por pendência (CV08)
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("CT15 - Usuário com pendência tem o empréstimo recusado")
    void usuarioComPendenciaTemEmprestimoRecusado() {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.GRADUACAO;
        boolean possuiPendencias = true;

        // Act
        PendenciaFinanceiraException erro = assertThrows(PendenciaFinanceiraException.class,
                () -> calculadora.validarEmprestimo(perfil, 0, 1, possuiPendencias));

        // Assert
        assertInstanceOf(RegraNegocioException.class, erro);
        assertTrue(erro.getMessage().toLowerCase().contains("pend"));
    }

    @Test
    @DisplayName("CT16 - Pendência tem prioridade sobre o limite excedido")
    void pendenciaTemPrioridadeSobreLimiteExcedido() {
        // Arrange: 3 + 1 também excederia o limite da Graduação
        int livrosEmprestados = 3;
        int livrosSolicitados = 1;

        // Act + Assert
        assertThrows(PendenciaFinanceiraException.class,
                () -> calculadora.validarEmprestimo(PerfilUsuario.GRADUACAO, livrosEmprestados, livrosSolicitados,
                        true));
    }

    // ---------------------------------------------------------------------
    // Entradas inválidas (CI01, CI04, CI05)
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("CT17 - Perfil nulo lança IllegalArgumentException")
    void perfilNuloLancaIllegalArgumentException() {
        // Arrange
        PerfilUsuario perfil = null;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.validarEmprestimo(perfil, 0, 1, false));

        // Assert
        assertTrue(erro.getMessage().toLowerCase().contains("perfil"));
    }

    @Test
    @DisplayName("CT18 - Livros emprestados negativo (-1) lança IllegalArgumentException")
    void livrosEmprestadosNegativoLancaIllegalArgumentException() {
        // Arrange
        int livrosEmprestados = -1;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.validarEmprestimo(PerfilUsuario.GRADUACAO, livrosEmprestados, 1, false));

        // Assert
        assertTrue(erro.getMessage().contains("emprestados"));
    }

    @ParameterizedTest(name = "livrosSolicitados = {0}")
    @ValueSource(ints = {0, -1})
    @DisplayName("CT19/CT20 - Livros solicitados menor que 1 lança IllegalArgumentException")
    void livrosSolicitadosMenorQueUmLancaIllegalArgumentException(int livrosSolicitados) {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.GRADUACAO;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.validarEmprestimo(perfil, 0, livrosSolicitados, false));

        // Assert
        assertTrue(erro.getMessage().contains("solicitados"));
    }
}
