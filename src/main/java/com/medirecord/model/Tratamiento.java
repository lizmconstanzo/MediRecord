package com.medirecord.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Tratamiento extends EntidadDeUsuario {

    private static final long serialVersionUID = 1L;

    private int medicamentoId;
    private int frecuenciaHoras;
    private LocalTime horaInicio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean activo = true;

    public Tratamiento() {
    }

    public int getMedicamentoId() {
        return medicamentoId;
    }

    public void setMedicamentoId(int medicamentoId) {
        this.medicamentoId = medicamentoId;
    }

    public int getFrecuenciaHoras() {
        return frecuenciaHoras;
    }

    public void setFrecuenciaHoras(int frecuenciaHoras) {
        this.frecuenciaHoras = frecuenciaHoras;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // ---- Comportamiento del dominio ----

    /** Un tratamiento está vigente si está activo y la fecha cae dentro de su rango. */
    public boolean estaVigente(LocalDate fecha) {
        if (!activo || fechaInicio == null || fecha == null || fecha.isBefore(fechaInicio)) {
            return false;
        }
        return fechaFin == null || !fecha.isAfter(fechaFin);
    }

    @Override
    public String validar() {
        String error = validarPropietario();
        if (error != null) {
            return error;
        }
        if (medicamentoId <= 0) {
            return "Debes seleccionar un medicamento.";
        }
        if (frecuenciaHoras <= 0 || frecuenciaHoras > 24) {
            return "La frecuencia debe estar entre 1 y 24 horas.";
        }
        if (horaInicio == null) {
            return "La hora de inicio es obligatoria.";
        }
        if (fechaInicio == null) {
            return "La fecha de inicio es obligatoria.";
        }
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            return "La fecha de fin no puede ser anterior a la de inicio.";
        }
        return null;
    }
}
