package com.medirecord.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.medirecord.model.ResumenMetricas;
import com.medirecord.service.AvisosMetricasService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/avisos-metricas")
public class AvisosMetricasServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final AvisosMetricasService avisosMetricasService = new AvisosMetricasService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        trasladarMensajesFlash(req);
        int usuarioId = obtenerUsuarioId(req);

        LocalDate desde = parseFecha(textoLimpio(req.getParameter("desde")));
        LocalDate hasta = parseFecha(textoLimpio(req.getParameter("hasta")));

        try {
            ResumenMetricas resumen = avisosMetricasService.obtenerResumenMetricas(usuarioId, desde, hasta);
            req.setAttribute("resumenMetricas", resumen);
            req.setAttribute("alertasStockBajo", resumen.getAlertasStockBajo());
            req.setAttribute("alertasVencimiento", resumen.getAlertasVencimiento());
            req.setAttribute("desde", desde != null ? desde.toString() : "");
            req.setAttribute("hasta", hasta != null ? hasta.toString() : "");
            irA(req, resp, "/avisos-metricas.jsp");
        } catch (SQLException e) {
            throw new ServletException("Error al calcular avisos y métricas", e);
        }
    }

    private LocalDate parseFecha(String texto) {
        if (texto == null || texto.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}