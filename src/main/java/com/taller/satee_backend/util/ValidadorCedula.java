/**
 * autor: Jair Patiño
 * fecha: 24/02/2026
 * descripción: Validador de Cédula Ecuatoriana (Algoritmo Módulo 10).
 */
package com.taller.satee_backend.util;

public final class ValidadorCedula {

    private ValidadorCedula() {
    }

    public static boolean validar(String cedula) {
        if (cedula == null || cedula.length() != 10 || !cedula.matches("\\d+")) {
            return false;
        }

        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || (provincia > 24 && provincia != 30)) {
            return false;
        }

        int tercerDigito = Integer.parseInt(cedula.substring(2, 3));
        if (tercerDigito >= 6) {
            return false;
        }

        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedula.charAt(i));
            if (i % 2 == 0) {
                int producto = digito * 2;
                suma += (producto >= 10) ? producto - 9 : producto;
            } else {
                suma += digito;
            }
        }

        int residuo = suma % 10;
        int digitoVerificadorCalculado = (residuo == 0) ? 0 : 10 - residuo;
        int digitoVerificadorReal = Character.getNumericValue(cedula.charAt(9));

        return digitoVerificadorCalculado == digitoVerificadorReal;
    }
}