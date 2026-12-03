package com.medirecord.util;

import org.mindrot.jbcrypt.BCrypt;

/** Utilidad estática para el hash de contraseñas con BCrypt (no se instancia). */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String encriptar(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /** Devuelve false (en vez de lanzar excepción) si el hash guardado es nulo o inválido. */
    public static boolean verificar(String password, String passwordHash) {
        if (password == null || passwordHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
