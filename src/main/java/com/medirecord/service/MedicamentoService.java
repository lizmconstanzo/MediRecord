package com.medirecord.service;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import com.medirecord.dao.MedicamentoDAO;
import com.medirecord.model.Medicamento;

public class MedicamentoService extends BaseService<Medicamento> {

    private final MedicamentoDAO medicamentoDAO;

    public MedicamentoService() {
        this(new MedicamentoDAO());
    }

    /** Constructor con inyección de dependencia (permite sustituir el DAO en pruebas). */
    public MedicamentoService(MedicamentoDAO medicamentoDAO) {
        this.medicamentoDAO = medicamentoDAO;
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
        return guardar(med, false);
    }

    public String actualizarMedicamento(Medicamento med) {
        return guardar(med, true);
    }

    public String eliminarMedicamento(int id, int usuarioId) {
        if (id <= 0) {
            return "El identificador del medicamento no es válido.";
        }
        if (usuarioId <= 0) {
            return "No se identificó el usuario propietario.";
        }
        try {
            return medicamentoDAO.eliminar(id, usuarioId) ? null : "No se pudo eliminar el medicamento.";
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Este medicamento tiene tratamientos asociados; elimínalos primero.";
        }
    }

    @Override
    protected String validarNegocio(Medicamento med, boolean esActualizacion) {
        // Al crear no se acepta un medicamento ya vencido; al editar sí (p. ej. corregir stock).
        if (!esActualizacion && med.estaVencido()) {
            return "La fecha de vencimiento no puede ser anterior a la fecha actual.";
        }
        return null;
    }

    @Override
    protected boolean persistir(Medicamento med, boolean esActualizacion) {
        return esActualizacion ? medicamentoDAO.actualizar(med) : medicamentoDAO.insertar(med);
    }

    @Override
    protected String mensajeErrorPersistencia(boolean esActualizacion) {
        return esActualizacion
                ? "No se pudo actualizar el medicamento (verifica que exista y pertenezca al usuario)."
                : "No se pudo guardar el medicamento en la base de datos.";
    }
}
