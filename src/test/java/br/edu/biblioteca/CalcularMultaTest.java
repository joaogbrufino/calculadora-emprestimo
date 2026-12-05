package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * RF02 — Cálculo de Multa por Atraso. Casos documentados em docs/casos-de-teste.md.
 * Cada teste segue o padrão AAA (Arrange, Act, Assert).
 */
@DisplayName("RF02 - calcularMulta")
class CalcularMultaTest {

    private CalculadoraEmprestimo calculadora;

    @BeforeEach
    void criarCalculadora() {
        calculadora = new CalculadoraEmprestimo();
    }

    // ---------------------------------------------------------------------
    // Tolerância (CV11) e faixa de 4 a 10 dias (CV12)
    // ---------------------------------------------------------------------

    @ParameterizedTest(name = "{0} - {1} dia(s) de atraso = R$ {2}")
    @CsvSource({
        "CT25, 0, 0.00",
        "CT26, 3, 0.00"
    })
    @DisplayName("CT25/CT26 - Atraso de até 3 dias é isento de multa")
    void atrasoDeAteTresDiasEIsentoDeMulta(String caso, int diasAtraso, BigDecimal multaEsperada) {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.GRADUACAO;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, perfil);

        // Assert
        assertEquals(multaEsperada, multa, caso);
    }

    @ParameterizedTest(name = "{0} - {1} dias de atraso = R$ {2}")
    @CsvSource({
        "CT27, 4,  10.00",
        "CT28, 7,  17.50",
        "CT29, 10, 25.00"
    })
    @DisplayName("CT27/CT28/CT29 - De 4 a 10 dias cobra R$ 2,50 por dia desde o 1º dia")
    void atrasoDeQuatroADezDiasCobraDoisECinquentaPorDia(String caso, int diasAtraso, BigDecimal multaEsperada) {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.GRADUACAO;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, perfil);

        // Assert
        assertEquals(multaEsperada, multa, caso);
    }

    @Test
    @DisplayName("CT38 - Multa é BigDecimal com 2 casas decimais")
    void multaERetornadaComDuasCasasDecimais() {
        // Arrange
        int diasAtraso = 7;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, PerfilUsuario.PROFESSOR);

        // Assert
        assertEquals(2, multa.scale());
    }

    // ---------------------------------------------------------------------
    // Entradas inválidas (CI06, CI01)
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("CT24 - Dias de atraso negativo (-1) lança IllegalArgumentException")
    void diasDeAtrasoNegativoLancaIllegalArgumentException() {
        // Arrange
        int diasAtraso = -1;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularMulta(diasAtraso, PerfilUsuario.GRADUACAO));

        // Assert
        assertTrue(erro.getMessage().contains("dias"));
    }

    @Test
    @DisplayName("CT36 - Perfil nulo no cálculo da multa lança IllegalArgumentException")
    void perfilNuloNoCalculoDaMultaLancaIllegalArgumentException() {
        // Arrange
        PerfilUsuario perfil = null;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularMulta(5, perfil));

        // Assert
        assertTrue(erro.getMessage().toLowerCase().contains("perfil"));
    }
}
