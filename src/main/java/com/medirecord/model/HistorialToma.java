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

package com.medirecord.model;

import java.sql.Timestamp;

public class HistorialToma extends Entidad {

    private static final long serialVersionUID = 1L;

    private int tratamientoId;
    private Timestamp fechaHoraProgramada;
    private Timestamp fechaHoraReal;
    private EstadoToma estado = EstadoToma.PENDIENTE;

    public HistorialToma() {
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
        this.estado = estado == null ? EstadoToma.PENDIENTE : estado;
    }

    // ---- Comportamiento del dominio ----

    /** Registra la toma como realizada en el instante indicado. */
    public void marcarTomada(Timestamp momento) {
        this.estado = EstadoToma.TOMADA;
        this.fechaHoraReal = momento;
    }

    public void marcarOmitida() {
        this.estado = EstadoToma.OMITIDA;
        this.fechaHoraReal = null;
    }

    @Override
    public String validar() {
        if (tratamientoId <= 0) {
            return "El tratamiento es obligatorio.";
        }
        if (fechaHoraProgramada == null) {
            return "La fecha y hora programada es obligatoria.";
        }
        if (estado == EstadoToma.TOMADA && fechaHoraReal == null) {
            return "Una toma realizada debe tener fecha y hora real.";
        }
        return null;
    }
}

package com.medirecord.model;

import java.sql.Timestamp;

public class HistorialToma extends Entidad {

    private static final long serialVersionUID = 1L;

    private int tratamientoId;
    private Timestamp fechaHoraProgramada;
    private Timestamp fechaHoraReal;
    private EstadoToma estado = EstadoToma.PENDIENTE;

    public HistorialToma() {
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
        this.estado = estado == null ? EstadoToma.PENDIENTE : estado;
    }

    // ---- Comportamiento del dominio ----

    /** Registra la toma como realizada en el instante indicado. */
    public void marcarTomada(Timestamp momento) {
        this.estado = EstadoToma.TOMADA;
        this.fechaHoraReal = momento;
    }

    public void marcarOmitida() {
        this.estado = EstadoToma.OMITIDA;
        this.fechaHoraReal = null;
    }

    @Override
    public String validar() {
        if (tratamientoId <= 0) {
            return "El tratamiento es obligatorio.";
        }
        if (fechaHoraProgramada == null) {
            return "La fecha y hora programada es obligatoria.";
        }
        if (estado == EstadoToma.TOMADA && fechaHoraReal == null) {
            return "Una toma realizada debe tener fecha y hora real.";
        }
        return null;
    }
}
