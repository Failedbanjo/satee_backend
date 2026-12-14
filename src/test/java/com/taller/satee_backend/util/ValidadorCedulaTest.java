package com.taller.satee_backend.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorCedulaTest {

    @Test
    void aceptaCedulasValidas() {
        assertTrue(ValidadorCedula.validar("1723179071"));
        assertTrue(ValidadorCedula.validar("1710034065"));
    }

    @Test
    void rechazaCedulasInvalidas() {
        assertFalse(ValidadorCedula.validar(null));
        assertFalse(ValidadorCedula.validar("172317907"));
        assertFalse(ValidadorCedula.validar("1234567890"));
        assertFalse(ValidadorCedula.validar("17231790AB"));
        assertFalse(ValidadorCedula.validar("9923179071"));
    }
}
