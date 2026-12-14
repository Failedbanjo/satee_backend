/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Reglas de cobro: equipos listos para entregar, entrega y envío del comprobante.
 */
package com.taller.satee_backend.service;

import com.taller.satee_backend.constantes.EstadosEquipo;
import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.exception.ApiException;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.util.EmailUtil;
import com.taller.satee_backend.util.HtmlUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FacturacionService {

    private static final Logger LOG = Logger.getLogger(FacturacionService.class.getName());

    private final EquipoDAO equipoDAO;

    @Inject
    public FacturacionService(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
    }

    /** Requerido por CDI para crear el proxy del bean. */
    protected FacturacionService() {
        this(null);
    }

    public List<Equipo> listarPendientesDeCobro() {
        return equipoDAO.obtenerPorEstado(EstadosEquipo.REPARADO);
    }

    /** Cierra la orden cuando el cliente paga y retira el equipo. */
    @Transactional
    public void entregar(int id) {
        Equipo equipo = buscar(id);
        if (!EstadosEquipo.REPARADO.equalsIgnoreCase(equipo.getEstado())) {
            throw new NegocioException("Solo se pueden entregar equipos reparados");
        }
        equipo.setEstado(EstadosEquipo.ENTREGADO);
    }

    /**
     * Envía el comprobante por correo.
     *
     * @param correo destino; si está vacío se usa el correo registrado del cliente
     */
    public void enviarComprobante(int id, String correo) {
        Equipo equipo = buscar(id);
        String destino = (correo == null || correo.isBlank()) ? equipo.getCorreoCliente() : correo.trim();
        if (destino == null || destino.isBlank()) {
            throw new NegocioException("Indique un correo para enviar el comprobante");
        }

        try {
            EmailUtil.enviarCorreo(destino, "Tu Comprobante SATEE", plantillaComprobante(equipo));
        } catch (MessagingException e) {
            LOG.log(Level.WARNING, "No se pudo enviar el comprobante", e);
            throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, "No se pudo enviar el correo");
        }
    }

    static String plantillaComprobante(Equipo equipo) {
        String cliente = HtmlUtil.escapar(equipo.getNombresCliente() + " " + equipo.getApellidosCliente());
        String detalle = HtmlUtil.escapar(equipo.getTipoEquipo() + " " + equipo.getMarca() + " " + equipo.getModelo());
        return "<h3>SATEE - Comprobante</h3>"
                + "<p>Orden N.º " + equipo.getId() + "</p>"
                + "<p>Cliente: " + cliente + "</p>"
                + "<p>Equipo: " + detalle + "</p>"
                + "<p>Total: $" + String.format(Locale.US, "%.2f", equipo.getCostoAproximado()) + "</p>";
    }

    private Equipo buscar(int id) {
        return equipoDAO.buscarPorId(id).orElseThrow(() -> new NoEncontradoException("El equipo no existe"));
    }
}
