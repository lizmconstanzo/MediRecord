package com.medirecord.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.medirecord.dao.MedicamentoDAO;
import com.medirecord.model.Medicamento;
import com.medirecord.model.Tratamiento;
import com.medirecord.service.TratamientoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/tratamientos")
public class TratamientoServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(TratamientoServlet.class.getName());

    private static final String VISTA_LISTA = "/tratamientos.jsp";
    private static final String VISTA_FORM = "/form-tratamiento.jsp";

    private transient TratamientoService tratamientoService;
    private transient MedicamentoDAO medicamentoDAO;

    public TratamientoServlet() {
        super();
        this.tratamientoService = new TratamientoService();
        this.medicamentoDAO = new MedicamentoDAO();
    }

    @Override
    public void init() throws ServletException {
        super.init();
        if (this.tratamientoService == null) {
            this.tratamientoService = new TratamientoService();
        }
        if (this.medicamentoDAO == null) {
            this.medicamentoDAO = new MedicamentoDAO();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        super.trasladarMensajesFlash(req);
        int usuarioId = super.obtenerUsuarioId(req);
        String accion = textoLimpio(req.getParameter("accion"));

        switch (accion) {
            case "nuevo" -> mostrarFormulario(req, resp, usuarioId, new Tratamiento(), false);
            case "editar" -> {
                int id = parseEntero(req.getParameter("id"), 0);
                Tratamiento existente = tratamientoService.buscarPorId(id, usuarioId);
                if (existente == null) {
                    super.flashError(req, "El tratamiento solicitado no existe.");
                    super.redirigir(req, resp, "/tratamientos");
                    return;
                }
                mostrarFormulario(req, resp, usuarioId, existente, true);
            }
            default -> listarTratamientos(req, resp, usuarioId);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int usuarioId = super.obtenerUsuarioId(req);
        String accion = textoLimpio(req.getParameter("accion"));

        try {
            switch (accion) {
                case "guardar" -> guardarTratamiento(req, resp, usuarioId);
                case "toggle" -> cambiarEstado(req, resp, usuarioId);
                case "eliminar" -> eliminarTratamiento(req, resp, usuarioId);
                default -> super.redirigir(req, resp, "/tratamientos");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error de base de datos en TratamientoServlet", e);
            super.flashError(req, "Ocurrió un error al procesar el tratamiento en la base de datos.");
            super.redirigir(req, resp, "/tratamientos");
        }
    }

    private void listarTratamientos(HttpServletRequest req, HttpServletResponse resp, int usuarioId)
            throws ServletException, IOException {
        List<Tratamiento> tratamientos = tratamientoService.listarPorUsuario(usuarioId);
        req.setAttribute("tratamientos", tratamientos);
        req.setAttribute("medicamentos", obtenerMedicamentosUsuario(usuarioId));
        super.irA(req, resp, VISTA_LISTA);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, int usuarioId,
                                   Tratamiento tratamiento, boolean esEdicion)
            throws ServletException, IOException {
        if (tratamiento.getFechaInicio() == null) {
            tratamiento.setFechaInicio(LocalDate.now());
        }
        if (tratamiento.getHoraInicio() == null) {
            tratamiento.setHoraInicio(LocalTime.of(8, 0));
        }
        req.setAttribute("tratamiento", tratamiento);
        req.setAttribute("esEdicion", esEdicion);
        req.setAttribute("medicamentos", obtenerMedicamentosUsuario(usuarioId));
        super.irA(req, resp, VISTA_FORM);
    }

    private void guardarTratamiento(HttpServletRequest req, HttpServletResponse resp, int usuarioId)
            throws ServletException, IOException, SQLException {
        int id = parseEntero(req.getParameter("id"), 0);
        boolean esEdicion = id > 0;

        Tratamiento tratamiento = new Tratamiento();
        if (esEdicion) {
            tratamiento.setId(id);
        }
        tratamiento.setUsuarioId(usuarioId);
        tratamiento.setMedicamentoId(parseEntero(req.getParameter("medicamentoId"), 0));
        tratamiento.setFrecuenciaHoras(parseEntero(req.getParameter("frecuenciaHoras"), 0));
        tratamiento.setActivo(req.getParameter("activo") != null);

        String horaTexto = textoLimpio(req.getParameter("horaInicio"));
        String fechaInicioTexto = textoLimpio(req.getParameter("fechaInicio"));
        String fechaFinTexto = textoLimpio(req.getParameter("fechaFin"));

        try {
            if (!horaTexto.isEmpty()) {
                tratamiento.setHoraInicio(LocalTime.parse(horaTexto));
            }
            if (!fechaInicioTexto.isEmpty()) {
                tratamiento.setFechaInicio(LocalDate.parse(fechaInicioTexto));
            }
            if (!fechaFinTexto.isEmpty()) {
                tratamiento.setFechaFin(LocalDate.parse(fechaFinTexto));
            }
        } catch (DateTimeParseException e) {
            req.setAttribute("mensajeError", "Revisa el formato de fecha y hora ingresado.");
            mostrarFormulario(req, resp, usuarioId, tratamiento, esEdicion);
            return;
        }

        String error = tratamientoService.guardarTratamiento(tratamiento, esEdicion);
        if (error != null) {
            req.setAttribute("mensajeError", error);
            mostrarFormulario(req, resp, usuarioId, tratamiento, esEdicion);
            return;
        }

        super.flashExito(req, esEdicion
                ? "Tratamiento actualizado correctamente."
                : "Tratamiento registrado y tomas programadas generadas.");
        super.redirigir(req, resp, "/tratamientos");
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse resp, int usuarioId)
            throws IOException, SQLException {
        int id = parseEntero(req.getParameter("id"), 0);
        boolean activo = Boolean.parseBoolean(textoLimpio(req.getParameter("activo")));

        if (id <= 0) {
            super.flashError(req, "Identificador de tratamiento no válido.");
            super.redirigir(req, resp, "/tratamientos");
            return;
        }

        boolean actualizado = tratamientoService.cambiarEstadoActivo(id, usuarioId, activo);
        if (actualizado) {
            super.flashExito(req, activo ? "Tratamiento activado." : "Tratamiento pausado.");
        } else {
            super.flashError(req, "No se pudo cambiar el estado del tratamiento.");
        }
        super.redirigir(req, resp, "/tratamientos");
    }

    private void eliminarTratamiento(HttpServletRequest req, HttpServletResponse resp, int usuarioId)
            throws IOException {
        int id = parseEntero(req.getParameter("id"), 0);
        if (id <= 0) {
            super.flashError(req, "Identificador de tratamiento no válido.");
            super.redirigir(req, resp, "/tratamientos");
            return;
        }

        boolean eliminado = tratamientoService.eliminarTratamiento(id, usuarioId);
        if (eliminado) {
            super.flashExito(req, "Tratamiento eliminado.");
        } else {
            super.flashError(req, "No se pudo eliminar el tratamiento.");
        }
        super.redirigir(req, resp, "/tratamientos");
    }

    private List<Medicamento> obtenerMedicamentosUsuario(int usuarioId) {
        if (medicamentoDAO == null || usuarioId <= 0) {
            return Collections.emptyList();
        }
        try {
            return medicamentoDAO.listarPorUsuario(usuarioId);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "No se pudieron cargar los medicamentos del usuario " + usuarioId, e);
            return Collections.emptyList();
        }
    }
}