package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Conversão de código textual para PerfilUsuario (perfil desconhecido, CI02 e CI03).
 * Cada teste segue o padrão AAA (Arrange, Act, Assert).
 */
@DisplayName("PerfilUsuario.porCodigo")
class PerfilUsuarioTest {

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
        "GRADUACAO,       GRADUACAO",
        "pos_graduacao,   POS_GRADUACAO",
        "' Professor ',   PROFESSOR"
    })
    @DisplayName("CT21 - Código conhecido é convertido, ignorando maiúsculas e espaços nas pontas")
    void codigoConhecidoEConvertidoNoPerfil(String codigo, PerfilUsuario perfilEsperado) {
        // Arrange (entrada fornecida pelo @CsvSource)

        // Act
        PerfilUsuario perfil = PerfilUsuario.porCodigo(codigo);

        // Assert
        assertEquals(perfilEsperado, perfil);
    }

    @Test
    @DisplayName("CT22 - Código desconhecido lança IllegalArgumentException")
    void codigoDesconhecidoLancaIllegalArgumentException() {
        // Arrange
        String codigo = "VISITANTE";

        // Act
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> PerfilUsuario.porCodigo(codigo));

        // Assert
        assertTrue(erro.getMessage().contains("VISITANTE"));
    }

    @ParameterizedTest(name = "código = \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("CT23 - Código nulo, vazio ou em branco lança IllegalArgumentException")
    void codigoNuloOuEmBrancoLancaIllegalArgumentException(String codigo) {
        // Arrange (entrada fornecida pelas fontes do teste parametrizado)

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> PerfilUsuario.porCodigo(codigo));
    }
}
