package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

    /** Livros já emprestados que, somados a 1 solicitado, excedem o limite da Graduação (3). */
    private static final int EMPRESTADOS_ACIMA_DO_LIMITE_GRADUACAO = 3;

    /** Objeto em teste, recriado antes de cada caso. */
    private CalculadoraEmprestimo calculadora;

    @BeforeEach
    void criarCalculadora() {
        calculadora = new CalculadoraEmprestimo();
    }

    private static String emMinusculas(String texto) {
        return texto.toLowerCase(Locale.ROOT);
    }

    /** Prazo de devolução por perfil (CV01, CV02, CV03). */
    @Nested
    @DisplayName("Prazo de devolução por perfil")
    class PrazoPorPerfil {

        @ParameterizedTest(name = "{0} - {1} dentro do limite recebe prazo de {2} dias")
        @CsvSource({
            "CT01, GRADUACAO,     15",
            "CT02, POS_GRADUACAO, 30",
            "CT03, PROFESSOR,     45"
        })
        @DisplayName("CT01/CT02/CT03 - Perfil dentro do limite recebe o prazo do perfil")
        void perfilDentroDoLimiteRecebePrazoDoPerfil(String caso, PerfilUsuario perfil, int prazoEsperado) {
            // Arrange
            int livrosEmprestados = 0;
            int livrosSolicitados = 1;
            boolean possuiPendencias = false;

            // Act
            int prazo = calculadora.validarEmprestimo(perfil, livrosEmprestados, livrosSolicitados,
                    possuiPendencias);

            // Assert
            assertEquals(prazoEsperado, prazo, caso);
        }
    }

    /** Bloqueio por limite: Análise do Valor Limite (limite - 1, limite, limite + 1). */
    @Nested
    @DisplayName("Bloqueio por limite de livros")
    class BloqueioPorLimite {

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

            // Act: a recusa é uma exceção de regra de negócio
            RegraNegocioException erro = assertThrows(LimiteEmprestimoExcedidoException.class,
                    () -> calculadora.validarEmprestimo(perfil, livrosEmprestados, livrosSolicitados,
                            possuiPendencias), caso);

            // Assert
            assertTrue(emMinusculas(erro.getMessage()).contains("limite"), caso + ": mensagem cita o limite");
        }

        @Test
        @DisplayName("CT14 - Extremo do int: Integer.MAX_VALUE emprestados + 1 é recusado (sem estouro da soma)")
        void somaNoExtremoDoIntNaoEstouraERecusaEmprestimo() {
            // Arrange
            int livrosEmprestados = Integer.MAX_VALUE;
            int livrosSolicitados = 1;

            // Act + Assert
            assertThrows(LimiteEmprestimoExcedidoException.class,
                    () -> calculadora.validarEmprestimo(PerfilUsuario.PROFESSOR, livrosEmprestados,
                            livrosSolicitados, false),
                    "A soma em int estouraria e aprovaria o empréstimo");
        }
    }

    /** Bloqueio por pendência (CV08). */
    @Nested
    @DisplayName("Bloqueio por pendência")
    class BloqueioPorPendencia {

        @Test
        @DisplayName("CT15 - Usuário com pendência tem o empréstimo recusado")
        void usuarioComPendenciaTemEmprestimoRecusado() {
            // Arrange
            PerfilUsuario perfil = PerfilUsuario.GRADUACAO;
            boolean possuiPendencias = true;

            // Act: a recusa é uma exceção de regra de negócio
            RegraNegocioException erro = assertThrows(PendenciaFinanceiraException.class,
                    () -> calculadora.validarEmprestimo(perfil, 0, 1, possuiPendencias));

            // Assert
            assertTrue(emMinusculas(erro.getMessage()).contains("pend"), "Mensagem cita a pendência");
        }

        @Test
        @DisplayName("CT16 - Pendência tem prioridade sobre o limite excedido")
        void pendenciaTemPrioridadeSobreLimiteExcedido() {
            // Arrange: 3 + 1 também excederia o limite da Graduação
            int livrosEmprestados = EMPRESTADOS_ACIMA_DO_LIMITE_GRADUACAO;
            int livrosSolicitados = 1;

            // Act + Assert
            assertThrows(PendenciaFinanceiraException.class,
                    () -> calculadora.validarEmprestimo(PerfilUsuario.GRADUACAO, livrosEmprestados,
                            livrosSolicitados, true),
                    "A pendência deve ser verificada antes do limite");
        }
    }

    /** Entradas inválidas (CI01, CI04, CI05). */
    @Nested
    @DisplayName("Entradas inválidas")
    class EntradasInvalidas {

        @Test
        @DisplayName("CT17 - Perfil nulo lança IllegalArgumentException")
        void perfilNuloLancaIllegalArgumentException() {
            // Arrange
            PerfilUsuario perfil = null;

            // Act
            IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                    () -> calculadora.validarEmprestimo(perfil, 0, 1, false));

            // Assert
            assertTrue(emMinusculas(erro.getMessage()).contains("perfil"), "Mensagem cita o perfil");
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
            assertTrue(erro.getMessage().contains("emprestados"), "Mensagem cita os livros emprestados");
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
            assertTrue(erro.getMessage().contains("solicitados"), "Mensagem cita os livros solicitados");
        }
    }
}
