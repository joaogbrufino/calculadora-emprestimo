package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * RF02 — Cálculo de Multa por Atraso. Casos documentados em docs/casos-de-teste.md.
 * Cada teste segue o padrão AAA (Arrange, Act, Assert).
 */
@DisplayName("RF02 - calcularMulta")
class CalcularMultaTest {

    /** Atraso dentro da faixa de R$ 2,50 por dia, usado no teste de formato monetário. */
    private static final int DIAS_FAIXA_INICIAL = 7;
    /** Atraso dentro da faixa excedente, usado para comparar os perfis. */
    private static final int DIAS_FAIXA_EXCEDENTE = 20;
    /** Atraso qualquer acima da tolerância, usado com perfil nulo. */
    private static final int DIAS_ACIMA_DA_TOLERANCIA = 5;
    /** Casas decimais esperadas em valores monetários. */
    private static final int CASAS_DECIMAIS = 2;

    /** Objeto em teste, recriado antes de cada caso. */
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
        int diasAtraso = DIAS_FAIXA_INICIAL;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, PerfilUsuario.PROFESSOR);

        // Assert
        assertEquals(CASAS_DECIMAIS, multa.scale(), "Valor monetário com 2 casas decimais");
    }

    // ---------------------------------------------------------------------
    // Acima de 10 dias (CV13) e teto de R$ 150,00 (CV14)
    // ---------------------------------------------------------------------

    @ParameterizedTest(name = "{0} - {1} dias de atraso = R$ {2}")
    @CsvSource({
        "CT30, 11, 30.00",
        "CT31, 20, 75.00",
        "CT32, 34, 145.00"
    })
    @DisplayName("CT30/CT31/CT32 - Acima de 10 dias cobra R$ 25,00 + R$ 5,00 por dia excedente")
    void atrasoAcimaDeDezDiasCobraCincoReaisPorDiaExcedente(String caso, int diasAtraso,
            BigDecimal multaEsperada) {
        // Arrange
        PerfilUsuario perfil = PerfilUsuario.POS_GRADUACAO;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, perfil);

        // Assert
        assertEquals(multaEsperada, multa, caso);
    }

    @ParameterizedTest(name = "{0} - {1} dias de atraso = R$ 150.00 (teto)")
    @CsvSource({
        "CT33, 35",
        "CT34, 36",
        "CT35, 2147483647"
    })
    @DisplayName("CT33/CT34/CT35 - A multa nunca ultrapassa o teto de R$ 150,00")
    void multaNuncaUltrapassaOTeto(String caso, int diasAtraso) {
        // Arrange
        BigDecimal teto = new BigDecimal("150.00");

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, PerfilUsuario.PROFESSOR);

        // Assert
        assertEquals(teto, multa, caso);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(PerfilUsuario.class)
    @DisplayName("CT37 - A multa não varia conforme o perfil")
    void multaNaoVariaConformeOPerfil(PerfilUsuario perfil) {
        // Arrange
        int diasAtraso = DIAS_FAIXA_EXCEDENTE;

        // Act
        BigDecimal multa = calculadora.calcularMulta(diasAtraso, perfil);

        // Assert
        assertEquals(new BigDecimal("75.00"), multa, "Multa de 20 dias para " + perfil);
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
        assertTrue(erro.getMessage().contains("dias"), "Mensagem cita os dias de atraso");
    }

    @Test
    @DisplayName("CT36 - Perfil nulo no cálculo da multa lança IllegalArgumentException")
    void perfilNuloNoCalculoDaMultaLancaIllegalArgumentException() {
        // Arrange
        PerfilUsuario perfil = null;

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularMulta(DIAS_ACIMA_DA_TOLERANCIA, perfil));

        // Assert
        assertTrue(erro.getMessage().toLowerCase(Locale.ROOT).contains("perfil"), "Mensagem cita o perfil");
    }
}
