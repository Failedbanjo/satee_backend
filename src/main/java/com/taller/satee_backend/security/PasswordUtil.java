/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Cifrado y comprobación de contraseñas con BCrypt.
 */
package com.taller.satee_backend.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String cifrar(String passwordPlana) {
        return BCrypt.hashpw(passwordPlana, BCrypt.gensalt());
    }

    /** Devuelve false (en lugar de fallar) si alguno de los valores falta o el hash no es BCrypt. */
    public static boolean coincide(String passwordPlana, String hash) {
        if (passwordPlana == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(passwordPlana, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
