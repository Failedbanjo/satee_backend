/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Último recurso para errores no previstos: validaciones de entidades (400), JSON mal formado (400), errores propios de JAX-RS (se respetan) y fallos internos (500, registrados en el log).
 */
package com.taller.satee_backend.exception;

import com.taller.satee_backend.dto.ErrorResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Provider
public class ErrorGeneralMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(ErrorGeneralMapper.class.getName());
    private static final String JSON_INVALIDO = "El formato de los datos enviados no es válido";

    @Override
    public Response toResponse(Throwable error) {
        // Una ApiException puede llegar envuelta (por ejemplo, por el interceptor de transacciones)
        ApiException apiException = buscarCausa(error, ApiException.class);
        if (apiException != null) {
            return construir(apiException.getEstado(), apiException.getMessage());
        }

        ConstraintViolationException validacion = buscarCausa(error, ConstraintViolationException.class);
        if (validacion != null) {
            return construir(Response.Status.BAD_REQUEST, mensajesDeValidacion(validacion));
        }

        if (esErrorDeLectura(error)) {
            return construir(Response.Status.BAD_REQUEST, JSON_INVALIDO);
        }

        if (error instanceof WebApplicationException webError) {
            // 404 de rutas inexistentes, 405 de método no permitido, etc.
            return webError.getResponse();
        }

        LOG.log(Level.SEVERE, "Error no controlado en la API", error);
        return construir(Response.Status.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private static Response construir(Response.Status estado, String mensaje) {
        return Response.status(estado)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(mensaje))
                .build();
    }

    private static String mensajesDeValidacion(ConstraintViolationException e) {
        return e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .distinct()
                .collect(Collectors.joining(". "));
    }

    /** Detecta JSON mal formado sin depender de un proveedor concreto (Jackson o JSON-B). */
    private static boolean esErrorDeLectura(Throwable error) {
        for (Throwable actual = error; actual != null; actual = actual.getCause()) {
            String nombre = actual.getClass().getName();
            if (nombre.startsWith("com.fasterxml.jackson") || nombre.startsWith("jakarta.json")) {
                return true;
            }
            if (actual.getCause() == actual) {
                break;
            }
        }
        return false;
    }

    static <T extends Throwable> T buscarCausa(Throwable error, Class<T> tipo) {
        for (Throwable actual = error; actual != null; actual = actual.getCause()) {
            if (tipo.isInstance(actual)) {
                return tipo.cast(actual);
            }
            if (actual.getCause() == actual) {
                break;
            }
        }
        return null;
    }
}
