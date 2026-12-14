/**
 * autor: Alexis Jair Patiño Cisneros
 * fecha: 14/12/2026
 * descripción: Reglas de las órdenes de trabajo: ingreso, instalaciones, diagnóstico y consultas por rol.
 */
package com.taller.satee_backend.service;

import com.taller.satee_backend.constantes.EstadosEquipo;
import com.taller.satee_backend.dao.EquipoDAO;
import com.taller.satee_backend.dto.DiagnosticoRequest;
import com.taller.satee_backend.exception.NegocioException;
import com.taller.satee_backend.exception.NoEncontradoException;
import com.taller.satee_backend.model.Equipo;
import com.taller.satee_backend.model.HistorialRepuesto;
import com.taller.satee_backend.security.UsuarioSesion;
import com.taller.satee_backend.util.ValidadorCedula;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class EquipoService {

    /** Valor del parámetro "modo" con el que el propietario ve solo sus propios equipos. */
    static final String MODO_PERSONAL = "personal";

    private final EquipoDAO equipoDAO;
    private final InventarioService inventarioService;

    @Inject
    public EquipoService(EquipoDAO equipoDAO, InventarioService inventarioService) {
        this.equipoDAO = equipoDAO;
        this.inventarioService = inventarioService;
    }

    /** Requerido por CDI para crear el proxy del bean. */
    protected EquipoService() {
        this(null, null);
    }

    /** Registra un equipo que entra al taller para reparación. */
    @Transactional
    public void registrar(Equipo equipo) {
        prepararNuevo(equipo, EstadosEquipo.INGRESADO);
        equipoDAO.guardar(equipo);
    }

    /** Registra una instalación: no pasa por el taller y queda lista para cobrar. */
    @Transactional
    public void registrarInstalacion(DiagnosticoRequest solicitud) {
        Equipo equipo = solicitud == null ? null : solicitud.equipo;
        prepararNuevo(equipo, EstadosEquipo.REPARADO);
        equipoDAO.guardar(equipo);
        cargarRepuesto(equipo, solicitud);
    }

    /** Guarda el diagnóstico de un equipo existente y, si se indica, descuenta el repuesto usado. */
    @Transactional
    public void actualizarDiagnostico(int id, DiagnosticoRequest solicitud) {
        if (solicitud == null || solicitud.equipo == null) {
            throw new NegocioException("Faltan los datos del equipo");
        }
        if (equipoDAO.buscarPorId(id).isEmpty()) {
            throw new NoEncontradoException("El equipo no existe");
        }
        Equipo equipo = solicitud.equipo;
        equipo.setId(id);
        cargarRepuesto(equipo, solicitud);
        equipoDAO.actualizar(equipo);
    }

    /**
     * El propietario ve todos los equipos (salvo en modo personal); un técnico, solo los suyos.
     * El rol y el usuario salen del token, no de parámetros que el cliente podría alterar.
     */
    public List<Equipo> listar(String modo, String busqueda, UsuarioSesion sesion) {
        if (busqueda != null && !busqueda.isBlank()) {
            return equipoDAO.buscar(busqueda, sesion.esPropietario() ? null : sesion.getUsername());
        }
        boolean vistaGlobal = sesion.esPropietario() && !MODO_PERSONAL.equals(modo);
        return vistaGlobal ? equipoDAO.obtenerTodos() : equipoDAO.obtenerPorTecnico(sesion.getUsername());
    }

    public List<HistorialRepuesto> obtenerRepuestosUsados(int equipoId) {
        return inventarioService.obtenerConsumoDeEquipo(equipoId);
    }

    private static void prepararNuevo(Equipo equipo, String estadoInicial) {
        if (equipo == null) {
            throw new NegocioException("Faltan los datos del equipo");
        }
        if (!ValidadorCedula.validar(equipo.getCedulaCliente())) {
            throw new NegocioException("Cédula del cliente inválida.");
        }
        equipo.setId(0);
        equipo.setEstado(estadoInicial);
    }

    /** Suma al costo del equipo el valor del repuesto instalado (si la solicitud trae uno). */
    private void cargarRepuesto(Equipo equipo, DiagnosticoRequest solicitud) {
        if (solicitud.usaRepuesto()) {
            double costoRepuestos = inventarioService.consumir(solicitud.idRepuesto, solicitud.cantidad, equipo.getId());
            equipo.setCostoAproximado(equipo.getCostoAproximado() + costoRepuestos);
        }
    }
}
