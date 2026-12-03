package com.medirecord.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.medirecord.model.Medicamento;
import com.medirecord.service.MedicamentoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/medicamentos")
public class MedicamentoServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;
    private static final String MSG_FECHA_INVALIDA = "La fecha de vencimiento no es válida.";

    private MedicamentoService medicamentoService;

    @Override
    public void init() throws ServletException {
        this.medicamentoService = new MedicamentoService();
    }

    // requiereSesion() = true (valor por defecto de BaseServlet)

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int usuarioId = obtenerUsuarioId(req);
        trasladarMensajesFlash(req);

        if ("editar".equals(req.getParameter("accion"))) {
            int idEditar = parseEntero(req.getParameter("id"), -1);
            Medicamento medEditar = medicamentoService.obtenerMedicamento(idEditar, usuarioId);
            if (medEditar != null) {
                req.setAttribute("medicamentoEditar", medEditar);
            } else {
                req.setAttribute(ATTR_ERROR, "No se encontró el medicamento solicitado.");
            }
        }

        List<Medicamento> lista = medicamentoService.listarMedicamentos(usuarioId);
        req.setAttribute("listaMedicamentos", lista);
        irA(req, resp, "/medicamentos.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int usuarioId = obtenerUsuarioId(req);
        String accion = req.getParameter("accion");
        if (accion == null) {
            accion = "crear";
        }

        String error;
        String exito;

        switch (accion) {
            case "eliminar" -> {
                int id = parseEntero(req.getParameter("id"), -1);
                error = medicamentoService.eliminarMedicamento(id, usuarioId);
                exito = "Medicamento eliminado correctamente.";
            }
            case "actualizar" -> {
                Medicamento med = construirMedicamento(req, usuarioId, true);
                error = med == null ? MSG_FECHA_INVALIDA : medicamentoService.actualizarMedicamento(med);
                exito = "Medicamento actualizado correctamente.";
            }
            default -> {
                Medicamento med = construirMedicamento(req, usuarioId, false);
                error = med == null ? MSG_FECHA_INVALIDA : medicamentoService.crearMedicamento(med);
                exito = "Medicamento registrado correctamente.";
            }
        }

        if (error != null) {
            flashError(req, error);
        } else {
            flashExito(req, exito);
        }
        redirigir(req, resp, "/medicamentos");
    }

    /** Construye el medicamento desde el formulario; devuelve null si la fecha no se puede leer. */
    private Medicamento construirMedicamento(HttpServletRequest req, int usuarioId, boolean incluirId) {
        Medicamento med = new Medicamento();
        if (incluirId) {
            med.setId(parseEntero(req.getParameter("id"), -1));
        }
        med.setUsuarioId(usuarioId);
        med.setNombre(textoLimpio(req.getParameter("nombre")));
        med.setDosis(textoLimpio(req.getParameter("dosis")));
        med.setPresentacion(textoLimpio(req.getParameter("presentacion")));
        med.setStockActual(parseEntero(req.getParameter("stockActual"), -1));

        String fechaStr = textoLimpio(req.getParameter("fechaVencimiento"));
        if (!fechaStr.isEmpty()) {
            try {
                med.setFechaVencimiento(LocalDate.parse(fechaStr));
            } catch (DateTimeParseException e) {
                return null;
            }
        }
        return med;
    }
}
