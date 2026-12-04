package com.medirecord.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.medirecord.model.EstadoToma;
import com.medirecord.model.HistorialToma;
import com.medirecord.model.Usuario;
import com.medirecord.service.HistorialTomaService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/tomas")
public class TomaServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final HistorialTomaService historialTomaService = new HistorialTomaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int usuarioId = resolverUsuarioId(req);
        String vista = req.getParameter("vista");

        try {
            Timestamp ahora = new Timestamp(System.currentTimeMillis());

            if ("historial".equalsIgnoreCase(vista)) {
                String estadoParam = req.getParameter("estado");
                String desdeParam = req.getParameter("desde");
                String hastaParam = req.getParameter("hasta");

                EstadoToma estadoFiltro = parsearEstado(estadoParam);
                Timestamp desde = parsearFechaInicio(desdeParam);
                Timestamp hasta = parsearFechaFin(hastaParam);

                List<HistorialToma> tomas = historialTomaService.listarTomasConVencidasActualizadas(
                        usuarioId, null, estadoFiltro, desde, hasta, ahora);

                req.setAttribute("tomas", tomas);
                req.setAttribute("filtroEstado", estadoParam != null ? estadoParam.trim().toUpperCase() : "");
                req.setAttribute("filtroDesde", desdeParam != null ? desdeParam.trim() : "");
                req.setAttribute("filtroHasta", hastaParam != null ? hastaParam.trim() : "");
                irA(req, resp, "/historial.jsp");
            } else {
                LocalDate hoy = LocalDate.now();
                Timestamp desde = Timestamp.valueOf(LocalDateTime.of(hoy, LocalTime.MIN));
                Timestamp hasta = Timestamp.valueOf(LocalDateTime.of(hoy, LocalTime.MAX));

                List<HistorialToma> tomas = historialTomaService.listarTomasConVencidasActualizadas(
                        usuarioId, null, null, desde, hasta, ahora);

                req.setAttribute("tomas", tomas);
                irA(req, resp, "/hoy.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException("Error al cargar las tomas", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int usuarioId = resolverUsuarioId(req);
        String accion = req.getParameter("accion");
        String idParam = req.getParameter("id");

        try {
            int tomaId = Integer.parseInt(idParam);
            boolean ok = false;

            if ("tomar".equalsIgnoreCase(accion)) {
                ok = historialTomaService.marcarComoTomada(
                        tomaId, usuarioId, new Timestamp(System.currentTimeMillis()));
                req.getSession().setAttribute("mensaje",
                        ok ? "Toma registrada y stock actualizado." : "No se pudo registrar la toma (revisa stock o estado).");
            } else if ("omitir".equalsIgnoreCase(accion)) {
                ok = historialTomaService.omitirToma(tomaId, usuarioId);
                req.getSession().setAttribute("mensaje",
                        ok ? "Toma marcada como omitida." : "No se pudo omitir la toma.");
            }
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("error", "Identificador de toma no válido.");
        } catch (SQLException e) {
            throw new ServletException("Error al actualizar el estado de la toma", e);
        }

        redirigir(req, resp, "/tomas");
    }

    private EstadoToma parsearEstado(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return EstadoToma.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Timestamp parsearFechaInicio(String fechaStr) {
        if (fechaStr == null || fechaStr.isBlank()) {
            return null;
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaStr.trim());
            return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.MIN));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Timestamp parsearFechaFin(String fechaStr) {
        if (fechaStr == null || fechaStr.isBlank()) {
            return null;
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaStr.trim());
            return Timestamp.valueOf(LocalDateTime.of(fecha, LocalTime.MAX));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private int resolverUsuarioId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object usuarioObj = session.getAttribute(ATTR_USUARIO);
            if (usuarioObj instanceof Usuario usuario && usuario.getId() > 0) {
                return usuario.getId();
            }
        }
        return 1;
    }
}