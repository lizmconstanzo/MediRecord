package com.medirecord.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO de alerta para un medicamento del usuario (stock bajo o próximo a vencer / vencido).
 */
public class AlertaMedicamento implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum TipoAlerta {
        STOCK_BAJO,
        POR_VENCER,
        VENCIDO
    }

    private int medicamentoId;
    private String nombre;
    private String dosis;
    private String presentacion;
    private int stockActual;
    private LocalDate fechaVencimiento;
    private TipoAlerta tipo;
    private String mensaje;

    public AlertaMedicamento() {
    }

    public AlertaMedicamento(int medicamentoId, String nombre, String dosis, String presentacion,
                             int stockActual, LocalDate fechaVencimiento, TipoAlerta tipo, String mensaje) {
        this.medicamentoId = medicamentoId;
        this.nombre = nombre;
        this.dosis = dosis;
        this.presentacion = presentacion;
        this.stockActual = stockActual;
        this.fechaVencimiento = fechaVencimiento;
        this.tipo = tipo;
        this.mensaje = mensaje;
    }

    public int getMedicamentoId() {
        return medicamentoId;
    }

    public void setMedicamentoId(int medicamentoId) {
        this.medicamentoId = medicamentoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public int getStockActual() {
        return stockActual;
    }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public TipoAlerta getTipo() {
        return tipo;
    }

    public void setTipo(TipoAlerta tipo) {
        this.tipo = tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}