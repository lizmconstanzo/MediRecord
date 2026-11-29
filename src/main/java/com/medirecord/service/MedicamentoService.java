package com.medirecord.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import com.medirecord.dao.MedicamentoDAO;
import com.medirecord.model.Medicamento;

public class MedicamentoService {

    private final MedicamentoDAO medicamentoDAO;

    public MedicamentoService() {
        this.medicamentoDAO = new MedicamentoDAO();
    }

    public List<Medicamento> listarMedicamentos(int usuarioId) {
        return medicamentoDAO.listarPorUsuario(usuarioId);
    }

    public Medicamento obtenerMedicamento(int id, int usuarioId) {
        if (id <= 0 || usuarioId <= 0) {
            return null;
        }
        return medicamentoDAO.buscarPorId(id, usuarioId);
    }

    public String crearMedicamento(Medicamento med) {
        String errorValidacion = validarMedicamento(med, false);
        if (errorValidacion != null) {
            return errorValidacion;
        }
        boolean insertado = medicamentoDAO.insertar(med);
        return insertado ? null : "No se pudo guardar el medicamento en la base de datos.";
    }

    public String actualizarMedicamento(Medicamento med) {
        String errorValidacion = validarMedicamento(med, true);
        if (errorValidacion != null) {
            return errorValidacion;
        }
        boolean actualizado = medicamentoDAO.actualizar(med);
        return actualizado ? null : "No se pudo actualizar el medicamento (verifica que exista y pertenezca al usuario).";
    }

    public String eliminarMedicamento(int id, int usuarioId) {
        if (id <= 0) {
            return "El identificador del medicamento no es válido.";
        }
        if (usuarioId <= 0) {
            return "No se identificó el usuario propietario.";
        }
        boolean eliminado = medicamentoDAO.eliminar(id, usuarioId);
        return eliminado ? null : "No se pudo eliminar el medicamento.";
    }

    private String validarMedicamento(Medicamento med, boolean requiereId) {
        if (med == null) {
            return "Los datos del medicamento son obligatorios.";
        }
        if (requiereId && med.getId() <= 0) {
            return "El identificador del medicamento no es válido.";
        }
        if (med.getUsuarioId() <= 0) {
            return "No se identificó el usuario del medicamento.";
        }
        if (med.getNombre() == null || med.getNombre().trim().isEmpty()) {
            return "El nombre del medicamento es obligatorio.";
        }
        if (med.getNombre().trim().length() > 120) {
            return "El nombre del medicamento no puede superar los 120 caracteres.";
        }
        if (med.getStockActual() < 0) {
            return "El stock no puede ser menor que 0.";
        }
        Date fechaVenc = med.getFechaVencimiento();
        if (fechaVenc == null) {
            return "La fecha de vencimiento es obligatoria.";
        }
        LocalDate fechaLocal = fechaVenc.toLocalDate();
        if (fechaLocal.getYear() < 1900) {
            return "La fecha de vencimiento no es válida.";
        }
        if (fechaLocal.isBefore(LocalDate.now())) {
            return "La fecha de vencimiento no puede ser anterior a la fecha actual.";
        }
        return null;
    }
}