package com.medirecord.model;

import java.sql.Timestamp;

public class HistorialToma {
    private int id;
    private int tratamientoId;
    private Timestamp fechaHoraProgramada;
    private Timestamp fechaHoraReal;
    private EstadoToma estado;

    public HistorialToma() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTratamientoId() {
        return tratamientoId;
    }

    public void setTratamientoId(int tratamientoId) {
        this.tratamientoId = tratamientoId;
    }

    public Timestamp getFechaHoraProgramada() {
        return fechaHoraProgramada;
    }

    public void setFechaHoraProgramada(Timestamp fechaHoraProgramada) {
        this.fechaHoraProgramada = fechaHoraProgramada;
    }

    public Timestamp getFechaHoraReal() {
        return fechaHoraReal;
    }

    public void setFechaHoraReal(Timestamp fechaHoraReal) {
        this.fechaHoraReal = fechaHoraReal;
    }

    public EstadoToma getEstado() {
        return estado;
    }

    public void setEstado(EstadoToma estado) {
        this.estado = estado;
    }
}