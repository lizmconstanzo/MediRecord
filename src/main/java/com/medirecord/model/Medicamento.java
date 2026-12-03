package com.medirecord.model;

import java.time.LocalDate;

public class Medicamento extends EntidadDeUsuario {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String dosis;
    private String presentacion;
    private int stockActual;
    private LocalDate fechaVencimiento;

    public Medicamento() {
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

    // ---- Comportamiento del dominio ----

    public boolean tieneStock() {
        return stockActual > 0;
    }

    public boolean estaVencido() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    @Override
    public String validar() {
        String error = validarPropietario();
        if (error != null) {
            return "No se identificó el usuario del medicamento.";
        }
        if (esVacio(nombre)) {
            return "El nombre del medicamento es obligatorio.";
        }
        if (nombre.trim().length() > 120) {
            return "El nombre del medicamento no puede superar los 120 caracteres.";
        }
        if (dosis != null && dosis.trim().length() > 80) {
            return "La dosis no puede superar los 80 caracteres.";
        }
        if (presentacion != null && presentacion.trim().length() > 80) {
            return "La presentación no puede superar los 80 caracteres.";
        }
        if (stockActual < 0) {
            return "El stock no puede ser menor que 0.";
        }
        if (fechaVencimiento == null) {
            return "La fecha de vencimiento es obligatoria.";
        }
        if (fechaVencimiento.getYear() < 1900) {
            return "La fecha de vencimiento no es válida.";
        }
        return null;
    }
}
