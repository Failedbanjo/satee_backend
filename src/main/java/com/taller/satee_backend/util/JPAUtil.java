/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 26/02/2026
 * descripción: Optimizador de Base de Datos (Singleton).
 */
package com.taller.satee_backend.util; // <-- PAQUETE CORREGIDO

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {
    private static final String PERSISTENCE_UNIT_NAME = "TallerPU";
    private static EntityManagerFactory factory;

    public static EntityManagerFactory getEntityManagerFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
            System.out.println("🚀 [SATEE] Conexión a Base de Datos INICIADA con éxito.");
        }
        return factory;
    }

    public static void shutdown() {
        if (factory != null) {
            factory.close();
            System.out.println("🛑 [SATEE] Conexión a Base de Datos CERRADA.");
        }
    }
}