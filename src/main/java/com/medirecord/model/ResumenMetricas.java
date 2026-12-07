package com.medirecord.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO con el resumen de adherencia/cumplimiento de tomas y alertas de medicamentos.
 */
public class ResumenMetricas implements Serializable {

    private static final long serialVersionUID = 1L;

    private int totalTomas;
    private int tomasRealizadas;
    private int tomasOmitidas;
    private int tomasPendientes;
    private double porcentajeCumplimiento;
    private List<AlertaMedicamento> alertasStockBajo = new ArrayList<>();
    private List<AlertaMedicamento> alertasVencimiento = new ArrayList<>();

    public ResumenMetricas() {
    }

    public int getTotalTomas() {
        return totalTomas;
    }

    public void setTotalTomas(int totalTomas) {
        this.totalTomas = totalTomas;
    }

    public int getTomasRealizadas() {
        return tomasRealizadas;
    }

    public void setTomasRealizadas(int tomasRealizadas) {
        this.tomasRealizadas = tomasRealizadas;
    }

    public int getTomasOmitidas() {
        return tomasOmitidas;
    }

    public void setTomasOmitidas(int tomasOmitidas) {
        this.tomasOmitidas = tomasOmitidas;
    }

    public int getTomasPendientes() {
        return tomasPendientes;
    }

    public void setTomasPendientes(int tomasPendientes) {
        this.tomasPendientes = tomasPendientes;
    }

    public double getPorcentajeCumplimiento() {
        return porcentajeCumplimiento;
    }

    public void setPorcentajeCumplimiento(double porcentajeCumplimiento) {
        this.porcentajeCumplimiento = porcentajeCumplimiento;
    }

    public List<AlertaMedicamento> getAlertasStockBajo() {
        return alertasStockBajo;
    }

    public void setAlertasStockBajo(List<AlertaMedicamento> alertasStockBajo) {
        this.alertasStockBajo = alertasStockBajo != null ? alertasStockBajo : new ArrayList<>();
    }

    public List<AlertaMedicamento> getAlertasVencimiento() {
        return alertasVencimiento;
    }

    public void setAlertasVencimiento(List<AlertaMedicamento> alertasVencimiento) {
        this.alertasVencimiento = alertasVencimiento != null ? alertasVencimiento : new ArrayList<>();
    }

    public int getTotalAlertas() {
        return alertasStockBajo.size() + alertasVencimiento.size();
    }
}