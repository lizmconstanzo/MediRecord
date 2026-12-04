package com.medirecord.service;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.medirecord.dao.HistorialTomasDAO;
import com.medirecord.model.EstadoToma;
import com.medirecord.model.HistorialToma;

public class HistorialTomaService {

    private final HistorialTomasDAO historialTomasDAO;

    public HistorialTomaService() {
        this.historialTomasDAO = new HistorialTomasDAO();
    }

    public HistorialTomaService(HistorialTomasDAO historialTomasDAO) {
        this.historialTomasDAO = historialTomasDAO;
    }

    public List<HistorialToma> listarTomasConVencidasActualizadas(int usuarioId,
                                                                 Integer medicamentoId,
                                                                 EstadoToma estado,
                                                                 Timestamp desde,
                                                                 Timestamp hasta,
                                                                 Timestamp ahora) throws SQLException {
        validarIdPositivo(usuarioId, "usuarioId");
        Timestamp referencia = (ahora != null) ? ahora : new Timestamp(System.currentTimeMillis());
        historialTomasDAO.marcarVencidasComoOmitidas(usuarioId, referencia);
        return historialTomasDAO.listarPorUsuario(usuarioId, medicamentoId, estado, desde, hasta);
    }

    public boolean marcarComoTomada(int tomaId, int usuarioId, Timestamp fechaHoraReal) throws SQLException {
        validarIdPositivo(tomaId, "tomaId");
        validarIdPositivo(usuarioId, "usuarioId");
        Timestamp real = (fechaHoraReal != null) ? fechaHoraReal : new Timestamp(System.currentTimeMillis());
        return historialTomasDAO.marcarComoTomadaTransaccional(tomaId, usuarioId, real);
    }

    public boolean omitirToma(int tomaId, int usuarioId) throws SQLException {
        validarIdPositivo(tomaId, "tomaId");
        validarIdPositivo(usuarioId, "usuarioId");
        return historialTomasDAO.actualizarEstado(tomaId, usuarioId, EstadoToma.OMITIDA);
    }

    public int generarTomasProgramadas(int tratamientoId,
                                       int usuarioId,
                                       int frecuenciaHoras,
                                       LocalTime horaInicio,
                                       LocalDate fechaInicioTratamiento,
                                       LocalDate fechaFinTratamiento,
                                       LocalDate fechaInicioRango,
                                       LocalDate fechaFinRango,
                                       boolean activo) throws SQLException {
        validarIdPositivo(tratamientoId, "tratamientoId");
        validarIdPositivo(usuarioId, "usuarioId");
        if (!activo || frecuenciaHoras <= 0) {
            return 0;
        }
        if (horaInicio == null || fechaInicioTratamiento == null || fechaInicioRango == null || fechaFinRango == null) {
            throw new IllegalArgumentException("Las fechas y hora de inicio son obligatorias para generar tomas.");
        }
        if (fechaFinTratamiento != null && fechaFinTratamiento.isBefore(fechaInicioTratamiento)) {
            throw new IllegalArgumentException("La fecha de fin del tratamiento no puede ser anterior a la fecha de inicio.");
        }
        if (fechaFinRango.isBefore(fechaInicioRango)) {
            throw new IllegalArgumentException("La fecha fin del rango no puede ser anterior a la fecha inicio.");
        }

        LocalDate inicioEfectivo = fechaInicioRango.isAfter(fechaInicioTratamiento)
                ? fechaInicioRango
                : fechaInicioTratamiento;
        LocalDate finEfectivo = (fechaFinTratamiento != null && fechaFinTratamiento.isBefore(fechaFinRango))
                ? fechaFinTratamiento
                : fechaFinRango;

        if (finEfectivo.isBefore(inicioEfectivo)) {
            return 0;
        }

        LocalDateTime cursor = LocalDateTime.of(inicioEfectivo, horaInicio);
        LocalDateTime limiteFin = LocalDateTime.of(finEfectivo, LocalTime.MAX);
        LocalDateTime inicioTratamientoDt = LocalDateTime.of(fechaInicioTratamiento, horaInicio);

        while (cursor.isBefore(inicioTratamientoDt)) {
            cursor = cursor.plusHours(frecuenciaHoras);
        }

        Timestamp desdeTs = Timestamp.valueOf(LocalDateTime.of(inicioEfectivo, LocalTime.MIN));
        Timestamp hastaTs = Timestamp.valueOf(limiteFin);

        List<HistorialToma> existentes = historialTomasDAO.listarPorTratamientoYRango(
                tratamientoId, usuarioId, desdeTs, hastaTs);
        Set<LocalDateTime> horariosExistentes = new HashSet<>();
        for (HistorialToma existente : existentes) {
            if (existente.getFechaHoraProgramada() != null) {
                horariosExistentes.add(existente.getFechaHoraProgramada().toLocalDateTime());
            }
        }

        List<HistorialToma> nuevas = new ArrayList<>();
        while (!cursor.isAfter(limiteFin)) {
            if (!horariosExistentes.contains(cursor)) {
                HistorialToma toma = new HistorialToma();
                toma.setTratamientoId(tratamientoId);
                toma.setFechaHoraProgramada(Timestamp.valueOf(cursor));
                toma.setFechaHoraReal(null);
                toma.setEstado(EstadoToma.PENDIENTE);
                nuevas.add(toma);
            }
            cursor = cursor.plusHours(frecuenciaHoras);
        }

        int insertadas = 0;
        for (HistorialToma toma : nuevas) {
            if (historialTomasDAO.insertar(toma)) {
                insertadas++;
            }
        }
        return insertadas;
    }

    private void validarIdPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser mayor que cero.");
        }
    }
}