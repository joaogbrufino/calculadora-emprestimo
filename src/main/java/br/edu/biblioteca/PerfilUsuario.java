package br.edu.biblioteca;

import java.util.Locale;

/**
 * Perfis de usuário aceitos pelo sistema de empréstimos.
 */
public enum PerfilUsuario {
    GRADUACAO,
    POS_GRADUACAO,
    PROFESSOR;

    public static PerfilUsuario porCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Perfil de usuário nulo ou em branco.");
        }
        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);
        for (PerfilUsuario perfil : values()) {
            if (perfil.name().equals(normalizado)) {
                return perfil;
            }
        }
        throw new IllegalArgumentException("Perfil de usuário desconhecido: " + codigo);
    }
}
