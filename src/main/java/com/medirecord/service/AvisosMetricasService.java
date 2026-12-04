package com.medirecord.service;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.medirecord.dao.MetricasDAO;
import com.medirecord.model.AlertaMedicamento;
import com.medirecord.model.AlertaMedicamento.TipoAlerta;
import com.medirecord.model.Medicamento;
import com.medirecord.model.ResumenMetricas;

public class AvisosMetricasService {

    public static final int UMBRAL_STOCK_BAJO_POR_DEFECTO = 5;
    public static final int DIAS_ALERTA_VENCIMIENTO_POR_DEFECTO = 30;

    private final MetricasDAO metricasDAO;
    private final HistorialTomaService historialTomaService;

    public AvisosMetricasService() {
        this(new MetricasDAO(), new HistorialTomaService());
    }

    public AvisosMetricasService(MetricasDAO metricasDAO, HistorialTomaService historialTomaService) {
        this.metricasDAO = metricasDAO;
        this.historialTomaService = historialTomaService;
    }

    public List<AlertaMedicamento> obtenerAlertasStockBajo(int usuarioId, int umbralStock) {
        if (usuarioId <= 0) {
            return List.of();
        }
        int limite = Math.max(0, umbralStock);
        List<Medicamento> meds = metricasDAO.listarMedicamentosStockBajo(usuarioId, limite);
        List<AlertaMedicamento> alertas = new ArrayList<>();

        for (Medicamento med : meds) {
            String msg = med.getStockActual() == 0
                    ? "Sin stock disponible (" + med.getNombre() + ")."
                    : "Stock bajo: quedan " + med.getStockActual() + " unidad(es).";
            alertas.add(new AlertaMedicamento(
                    med.getId(),
                    med.getNombre(),
                    med.getDosis(),
                    med.getPresentacion(),
                    med.getStockActual(),
                    med.getFechaVencimiento(),
                    TipoAlerta.STOCK_BAJO,
                    msg
            ));
        }
        return alertas;
    }

    public List<AlertaMedicamento> obtenerAlertasVencimiento(int usuarioId, int diasAnticipacion) {
        if (usuarioId <= 0) {
            return List.of();
        }
        int dias = Math.max(0, diasAnticipacion);
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.plusDays(dias);

        List<Medicamento> meds = metricasDAO.listarMedicamentosProximosAVencer(usuarioId, fechaLimite);
        List<AlertaMedicamento> alertas = new ArrayList<>();

        for (Medicamento med : meds) {
            LocalDate venc = med.getFechaVencimiento();
            if (venc == null) {
                continue;
            }
            boolean vencido = venc.isBefore(hoy);
            TipoAlerta tipo = vencido ? TipoAlerta.VENCIDO : TipoAlerta.POR_VENCER;
            String msg = vencido
                    ? "Medicamento vencido el " + venc + "."
                    : "Vence pronto el " + venc + ".";

            alertas.add(new AlertaMedicamento(
                    med.getId(),
                    med.getNombre(),
                    med.getDosis(),
                    med.getPresentacion(),
                    med.getStockActual(),
                    venc,
                    tipo,
                    msg
            ));
        }
        return alertas;
    }

    public ResumenMetricas obtenerResumenMetricas(int usuarioId, LocalDate desde, LocalDate hasta)
            throws SQLException {
        ResumenMetricas resumen = new ResumenMetricas();
        if (usuarioId <= 0) {
            return resumen;
        }

        Timestamp ahora = new Timestamp(System.currentTimeMillis());
        historialTomaService.listarTomasConVencidasActualizadas(usuarioId, null, null, null, null, ahora);

        Timestamp desdeTs = desde != null
                ? Timestamp.valueOf(LocalDateTime.of(desde, LocalTime.MIN))
                : null;
        Timestamp hastaTs = hasta != null
                ? Timestamp.valueOf(LocalDateTime.of(hasta, LocalTime.MAX))
                : null;

        int[] conteo = metricasDAO.contarTomasPorEstado(usuarioId, desdeTs, hastaTs);
        int realizadas = conteo[0];
        int omitidas = conteo[1];
        int pendientes = conteo[2];
        int total = realizadas + omitidas + pendientes;

        // Cumplimiento sobre tomas ya cerradas (realizadas + omitidas); si no hay ninguna, 0.0
        int cerradas = realizadas + omitidas;
        double porcentaje = cerradas > 0 ? (realizadas * 100.0) / cerradas : 0.0;
        double redondeado = Math.round(porcentaje * 100.0) / 100.0;

        resumen.setTotalTomas(total);
        resumen.setTomasRealizadas(realizadas);
        resumen.setTomasOmitidas(omitidas);
        resumen.setTomasPendientes(pendientes);
        resumen.setPorcentajeCumplimiento(redondeado);
        resumen.setAlertasStockBajo(obtenerAlertasStockBajo(usuarioId, UMBRAL_STOCK_BAJO_POR_DEFECTO));
        resumen.setAlertasVencimiento(obtenerAlertasVencimiento(usuarioId, DIAS_ALERTA_VENCIMIENTO_POR_DEFECTO));

        return resumen;
    }
}