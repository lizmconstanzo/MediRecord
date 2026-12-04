package com.medirecord.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.medirecord.dao.HistorialTomasDAO;
import com.medirecord.dao.TratamientoDAO;
import com.medirecord.model.Tratamiento;

public class TratamientoService extends BaseService<Tratamiento> {

    private final TratamientoDAO tratamientoDAO;
    private final HistorialTomaService historialTomaService;

    public TratamientoService() {
        super();
        this.tratamientoDAO = new TratamientoDAO();
        this.historialTomaService = new HistorialTomaService(new HistorialTomasDAO());
    }

    public TratamientoService(TratamientoDAO tratamientoDAO, HistorialTomaService historialTomaService) {
        super();
        this.tratamientoDAO = tratamientoDAO;
        this.historialTomaService = historialTomaService;
    }

    @Override
    protected String validarNegocio(Tratamiento entidad, boolean esActualizacion) {
        if (entidad.getFrecuenciaHoras() <= 0 || entidad.getFrecuenciaHoras() > 24) {
            return "La frecuencia debe estar entre 1 y 24 horas.";
        }
        return null;
    }

    @Override
    protected boolean persistir(Tratamiento entidad, boolean esActualizacion) {
        return esActualizacion ? tratamientoDAO.actualizar(entidad) : tratamientoDAO.insertar(entidad);
    }

    @Override
    protected String mensajeErrorPersistencia(boolean esActualizacion) {
        return esActualizacion
                ? "No se pudo actualizar el tratamiento."
                : "No se pudo registrar el tratamiento.";
    }

    public List<Tratamiento> listarPorUsuario(int usuarioId) {
        return tratamientoDAO.listarPorUsuario(usuarioId);
    }

    public Tratamiento buscarPorId(int id, int usuarioId) {
        return tratamientoDAO.buscarPorId(id, usuarioId);
    }

    public String guardarTratamiento(Tratamiento tratamiento, boolean esActualizacion) throws SQLException {
        String error = super.guardar(tratamiento, esActualizacion);
        if (error != null) {
            return error;
        }
        if (tratamiento.isActivo()) {
            generarTomasVentanaInicial(tratamiento);
        }
        return null;
    }

    public boolean cambiarEstadoActivo(int id, int usuarioId, boolean activo) throws SQLException {
        boolean ok = tratamientoDAO.cambiarEstadoActivo(id, usuarioId, activo);
        if (ok && activo) {
            Tratamiento t = tratamientoDAO.buscarPorId(id, usuarioId);
            if (t != null) {
                generarTomasVentanaInicial(t);
            }
        }
        return ok;
    }

    public boolean eliminarTratamiento(int id, int usuarioId) {
        return tratamientoDAO.eliminar(id, usuarioId);
    }

    private void generarTomasVentanaInicial(Tratamiento tratamiento) throws SQLException {
        if (tratamiento.getId() <= 0 || tratamiento.getHoraInicio() == null || tratamiento.getFechaInicio() == null) {
            return;
        }

        LocalDate inicio = tratamiento.getFechaInicio();
        LocalDate hoy = LocalDate.now();
        LocalDate desdeFecha = inicio.isAfter(hoy) ? inicio : hoy;

        LocalDate finCandidato = desdeFecha.plusDays(7);
        LocalDate hastaFecha = (tratamiento.getFechaFin() != null && tratamiento.getFechaFin().isBefore(finCandidato))
                ? tratamiento.getFechaFin()
                : finCandidato;

        if (!hastaFecha.isBefore(desdeFecha)) {
            historialTomaService.generarTomasProgramadas(
                    tratamiento.getId(),
                    tratamiento.getUsuarioId(),
                    tratamiento.getFrecuenciaHoras(),
                    tratamiento.getHoraInicio(),
                    tratamiento.getFechaInicio(),
                    tratamiento.getFechaFin(),
                    desdeFecha,
                    hastaFecha,
                    tratamiento.isActivo());
        }
    }
}