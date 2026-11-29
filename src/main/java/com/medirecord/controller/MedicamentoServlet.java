package com.medirecord.controller;

import java.io.IOException;
import java.sql.Date;
import java.util.List;

import com.medirecord.model.Medicamento;
import com.medirecord.model.Usuario;
import com.medirecord.service.MedicamentoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/medicamentos")
public class MedicamentoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private MedicamentoService medicamentoService;

    @Override
    public void init() throws ServletException {
        this.medicamentoService = new MedicamentoService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int usuarioId = obtenerUsuarioId(req);
        if (usuarioId <= 0) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // Mover mensajes flash de sesión a request para mostrarlos una sola vez
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object msgExito = session.getAttribute("mensajeExito");
            Object msgError = session.getAttribute("mensajeError");
            if (msgExito != null) {
                req.setAttribute("mensajeExito", msgExito);
                session.removeAttribute("mensajeExito");
            }
            if (msgError != null) {
                req.setAttribute("mensajeError", msgError);
                session.removeAttribute("mensajeError");
            }
        }

        String accion = req.getParameter("accion");
        if ("editar".equals(accion)) {
            int idEditar = parseEntero(req.getParameter("id"), -1);
            Medicamento medEditar = medicamentoService.obtenerMedicamento(idEditar, usuarioId);
            if (medEditar != null) {
                req.setAttribute("medicamentoEditar", medEditar);
            } else {
                req.setAttribute("mensajeError", "No se encontró el medicamento solicitado.");
            }
        }

        List<Medicamento> listaMedicamentos = medicamentoService.listarMedicamentos(usuarioId);
        req.setAttribute("listaMedicamentos", listaMedicamentos);

        req.getRequestDispatcher("/medicamentos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(true);

        int usuarioId = obtenerUsuarioId(req);
        if (usuarioId <= 0) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String accion = req.getParameter("accion");
        if (accion == null) {
            accion = "crear";
        }

        String error = null;
        String exito = null;

        switch (accion) {
            case "eliminar": {
                int id = parseEntero(req.getParameter("id"), -1);
                error = medicamentoService.eliminarMedicamento(id, usuarioId);
                if (error == null) {
                    exito = "Medicamento eliminado correctamente.";
                }
                break;
            }
            case "actualizar": {
                Medicamento med = construirMedicamentoDesdeRequest(req, usuarioId, true);
                error = medicamentoService.actualizarMedicamento(med);
                if (error == null) {
                    exito = "Medicamento actualizado correctamente.";
                }
                break;
            }
            case "crear":
            default: {
                Medicamento med = construirMedicamentoDesdeRequest(req, usuarioId, false);
                error = medicamentoService.crearMedicamento(med);
                if (error == null) {
                    exito = "Medicamento registrado correctamente.";
                }
                break;
            }
        }

        if (error != null) {
            session.setAttribute("mensajeError", error);
        } else if (exito != null) {
            session.setAttribute("mensajeExito", exito);
        }

        resp.sendRedirect(req.getContextPath() + "/medicamentos");
    }

    private Medicamento construirMedicamentoDesdeRequest(HttpServletRequest req, int usuarioId, boolean incluirId) {
        Medicamento med = new Medicamento();
        if (incluirId) {
            med.setId(parseEntero(req.getParameter("id"), -1));
        }
        med.setUsuarioId(usuarioId);

        String nombre = req.getParameter("nombre");
        med.setNombre(nombre != null ? nombre.trim() : "");

        String dosis = req.getParameter("dosis");
        med.setDosis(dosis != null ? dosis.trim() : "");

        String presentacion = req.getParameter("presentacion");
        med.setPresentacion(presentacion != null ? presentacion.trim() : "");

        med.setStockActual(parseEntero(req.getParameter("stockActual"), -1));

        String fechaStr = req.getParameter("fechaVencimiento");
        if (fechaStr != null && !fechaStr.trim().isEmpty()) {
            try {
                med.setFechaVencimiento(Date.valueOf(fechaStr.trim()));
            } catch (IllegalArgumentException e) {
                // Fecha inválida: se pasa año antiguo para que MedicamentoService rechace con mensaje claro
                med.setFechaVencimiento(Date.valueOf("1800-01-01"));
            }
        } else {
            med.setFechaVencimiento(null);
        }

        return med;
    }

    private int obtenerUsuarioId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object usuarioObj = session.getAttribute("usuario");
            if (usuarioObj instanceof Usuario) {
                return ((Usuario) usuarioObj).getId();
            }
            Object idObj = session.getAttribute("usuarioId");
            if (idObj instanceof Integer) {
                return (Integer) idObj;
            }
        }
        // TODO FASE 3: ELIMINAR este fallback antes de entregar (con login real, sin sesión debe devolver 0)
        // ADVERTENCIA: mientras exista, cualquier visitante actúa como el usuario 1.
        return 1;
    }

    private int parseEntero(String valor, int valorPorDefecto) {
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }
}