package com.taller.satee_backend.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void cifraYComprueba() {
        String hash = PasswordUtil.cifrar("satee246");

        assertNotEquals("satee246", hash);
        assertTrue(PasswordUtil.coincide("satee246", hash));
        assertFalse(PasswordUtil.coincide("otra", hash));
    }

    @Test
    void noFallaConDatosFaltantesOHashInvalido() {
        assertFalse(PasswordUtil.coincide(null, "x"));
        assertFalse(PasswordUtil.coincide("x", null));
        assertFalse(PasswordUtil.coincide("x", "no-es-bcrypt"));
    }
}
