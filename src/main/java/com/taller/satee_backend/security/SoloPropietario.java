/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Marca los endpoints que solo puede usar el PROPIETARIO (lo aplica SoloPropietarioFilter).
 */
package com.taller.satee_backend.security;

import jakarta.ws.rs.NameBinding;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface SoloPropietario {
}
