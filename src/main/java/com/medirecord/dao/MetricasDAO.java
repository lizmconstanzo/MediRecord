package com.medirecord.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.medirecord.model.EstadoToma;
import com.medirecord.model.Medicamento;
import com.medirecord.util.ConexionDB;

public class MetricasDAO {

    private static final Logger LOG = Logger.getLogger(MetricasDAO.class.getName());

    /**
     * Lista los medicamentos del usuario cuyo stock actual es menor o igual al umbral indicado.
     */
    public List<Medicamento> listarMedicamentosStockBajo(int usuarioId, int umbralStock) {
        String sql = "SELECT id, usuario_id, nombre, dosis, presentacion, stock_actual, fecha_vencimiento "
                   + "FROM medicamentos "
                   + "WHERE usuario_id = ? AND stock_actual <= ? "
                   + "ORDER BY stock_actual ASC, nombre ASC";

        List<Medicamento> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, umbralStock);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMedicamento(rs));
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al consultar medicamentos con stock bajo", e);
        }
        return lista;
    }

    /**
     * Lista los medicamentos del usuario con fecha de vencimiento no nula y menor o igual a la fecha límite.
     */
    public List<Medicamento> listarMedicamentosProximosAVencer(int usuarioId, LocalDate fechaLimite) {
        String sql = "SELECT id, usuario_id, nombre, dosis, presentacion, stock_actual, fecha_vencimiento "
                   + "FROM medicamentos "
                   + "WHERE usuario_id = ? AND fecha_vencimiento IS NOT NULL AND fecha_vencimiento <= ? "
                   + "ORDER BY fecha_vencimiento ASC, nombre ASC";

        List<Medicamento> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setDate(2, Date.valueOf(fechaLimite));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMedicamento(rs));
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al consultar medicamentos próximos a vencer", e);
        }
        return lista;
    }

    /**
     * Cuenta las tomas del usuario agrupadas por estado dentro de un rango opcional de fechas programadas.
     * Devuelve un arreglo de 3 enteros: [realizadas(TOMADA), omitidas(OMITIDA), pendientes(PENDIENTE)].
     */
    public int[] contarTomasPorEstado(int usuarioId, Timestamp desde, Timestamp hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT h.estado, COUNT(*) AS total "
              + "FROM historial_tomas h "
              + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
              + "WHERE t.usuario_id = ? ");

        List<Object> params = new ArrayList<>();
        params.add(usuarioId);

        if (desde != null) {
            sql.append("AND h.fecha_hora_programada >= ? ");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append("AND h.fecha_hora_programada <= ? ");
            params.add(hasta);
        }
        sql.append("GROUP BY h.estado");

        int realizadas = 0;
        int omitidas = 0;
        int pendientes = 0;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EstadoToma estado = EstadoToma.desdeTexto(rs.getString("estado"));
                    int total = rs.getInt("total");
                    switch (estado) {
                        case TOMADA -> realizadas += total;
                        case OMITIDA -> omitidas += total;
                        case PENDIENTE -> pendientes += total;
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error al consultar métricas de historial_tomas", e);
        }

        return new int[] { realizadas, omitidas, pendientes };
    }

    private Medicamento mapearMedicamento(ResultSet rs) throws SQLException {
        Medicamento med = new Medicamento();
        med.setId(rs.getInt("id"));
        med.setUsuarioId(rs.getInt("usuario_id"));
        med.setNombre(rs.getString("nombre"));
        med.setDosis(rs.getString("dosis"));
        med.setPresentacion(rs.getString("presentacion"));
        med.setStockActual(rs.getInt("stock_actual"));
        Date fecha = rs.getDate("fecha_vencimiento");
        med.setFechaVencimiento(fecha != null ? fecha.toLocalDate() : null);
        return med;
    }
}