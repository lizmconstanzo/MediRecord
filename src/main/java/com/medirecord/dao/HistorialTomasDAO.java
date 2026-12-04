package com.medirecord.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.medirecord.model.EstadoToma;
import com.medirecord.model.HistorialToma;
import com.medirecord.util.ConexionDB;

public class HistorialTomasDAO {

    public boolean insertar(HistorialToma toma) throws SQLException {
        String sql = "INSERT INTO historial_tomas (tratamiento_id, fecha_hora_programada, fecha_hora_real, estado) "
                   + "VALUES (?, ?, ?, ?)";
        EstadoToma estadoFinal = (toma.getEstado() != null) ? toma.getEstado() : EstadoToma.PENDIENTE;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, toma.getTratamientoId());
            ps.setTimestamp(2, toma.getFechaHoraProgramada());
            ps.setTimestamp(3, toma.getFechaHoraReal());
            ps.setString(4, estadoFinal.name());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        toma.setId(rs.getInt(1));
                    }
                }
                toma.setEstado(estadoFinal);
                return true;
            }
            return false;
        }
    }

    public List<HistorialToma> listarPorUsuario(int usuarioId, Integer medicamentoId, EstadoToma estado,
                                                Timestamp desde, Timestamp hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT h.id, h.tratamiento_id, h.fecha_hora_programada, h.fecha_hora_real, h.estado "
              + "FROM historial_tomas h "
              + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
              + "WHERE t.usuario_id = ? ");

        List<Object> params = new ArrayList<>();
        params.add(usuarioId);

        if (medicamentoId != null) {
            sql.append("AND t.medicamento_id = ? ");
            params.add(medicamentoId);
        }
        if (estado != null) {
            sql.append("AND h.estado = ? ");
            params.add(estado.name());
        }
        if (desde != null) {
            sql.append("AND h.fecha_hora_programada >= ? ");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append("AND h.fecha_hora_programada <= ? ");
            params.add(hasta);
        }
        sql.append("ORDER BY h.fecha_hora_programada ASC");

        List<HistorialToma> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFila(rs));
                }
            }
        }
        return lista;
    }

    public List<HistorialToma> listarPorTratamientoYRango(int tratamientoId,
                                                         int usuarioId,
                                                         Timestamp desde,
                                                         Timestamp hasta) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT h.id, h.tratamiento_id, h.fecha_hora_programada, h.fecha_hora_real, h.estado "
              + "FROM historial_tomas h "
              + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
              + "WHERE h.tratamiento_id = ? AND t.usuario_id = ? ");

        List<Object> params = new ArrayList<>();
        params.add(tratamientoId);
        params.add(usuarioId);

        if (desde != null) {
            sql.append("AND h.fecha_hora_programada >= ? ");
            params.add(desde);
        }
        if (hasta != null) {
            sql.append("AND h.fecha_hora_programada <= ? ");
            params.add(hasta);
        }
        sql.append("ORDER BY h.fecha_hora_programada ASC");

        List<HistorialToma> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFila(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Marca una toma como TOMADA y descuenta 1 unidad del stock del medicamento
     * dentro de una única transacción JDBC.
     */
    public boolean marcarComoTomadaTransaccional(int tomaId, int usuarioId, Timestamp fechaHoraReal)
            throws SQLException {
        String sqlConsulta = "SELECT h.estado, t.medicamento_id "
                           + "FROM historial_tomas h "
                           + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
                           + "WHERE h.id = ? AND t.usuario_id = ? FOR UPDATE";

        String sqlDescontarStock = "UPDATE medicamentos "
                                 + "SET stock_actual = stock_actual - 1 "
                                 + "WHERE id = ? AND usuario_id = ? AND stock_actual > 0";

        String sqlActualizarToma = "UPDATE historial_tomas "
                                 + "SET estado = ?, fecha_hora_real = ? "
                                 + "WHERE id = ? AND tratamiento_id IN (SELECT id FROM tratamientos WHERE usuario_id = ?)";

        Timestamp real = (fechaHoraReal != null) ? fechaHoraReal : new Timestamp(System.currentTimeMillis());

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int medicamentoId;
                try (PreparedStatement psConsulta = conn.prepareStatement(sqlConsulta)) {
                    psConsulta.setInt(1, tomaId);
                    psConsulta.setInt(2, usuarioId);
                    try (ResultSet rs = psConsulta.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        EstadoToma estadoActual = EstadoToma.desdeTexto(rs.getString("estado"));
                        if (estadoActual == EstadoToma.TOMADA) {
                            conn.rollback();
                            return false;
                        }
                        medicamentoId = rs.getInt("medicamento_id");
                    }
                }

                try (PreparedStatement psStock = conn.prepareStatement(sqlDescontarStock)) {
                    psStock.setInt(1, medicamentoId);
                    psStock.setInt(2, usuarioId);
                    if (psStock.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement psToma = conn.prepareStatement(sqlActualizarToma)) {
                    psToma.setString(1, EstadoToma.TOMADA.name());
                    psToma.setTimestamp(2, real);
                    psToma.setInt(3, tomaId);
                    psToma.setInt(4, usuarioId);
                    if (psToma.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                throw new SQLException("Error al procesar transacción de toma", e);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    // ignorar al cerrar conexión
                }
            }
        }
    }

    /**
     * Actualiza el estado a OMITIDA o PENDIENTE (sin descontar stock).
     */
    public boolean actualizarEstado(int tomaId, int usuarioId, EstadoToma nuevoEstado) throws SQLException {
        if (nuevoEstado == EstadoToma.TOMADA) {
            throw new IllegalArgumentException("Usa marcarComoTomadaTransaccional para pasar a TOMADA");
        }
        String sql = "UPDATE historial_tomas h "
                   + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
                   + "SET h.estado = ?, h.fecha_hora_real = NULL "
                   + "WHERE h.id = ? AND t.usuario_id = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, tomaId);
            ps.setInt(3, usuarioId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marca como OMITIDA todas las tomas PENDIENTE cuya fecha/hora programada ya venció.
     */
    public int marcarVencidasComoOmitidas(int usuarioId, Timestamp ahora) throws SQLException {
        String sql = "UPDATE historial_tomas h "
                   + "INNER JOIN tratamientos t ON h.tratamiento_id = t.id "
                   + "SET h.estado = ? "
                   + "WHERE t.usuario_id = ? AND h.estado = ? AND h.fecha_hora_programada < ?";

        Timestamp referencia = (ahora != null) ? ahora : new Timestamp(System.currentTimeMillis());

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, EstadoToma.OMITIDA.name());
            ps.setInt(2, usuarioId);
            ps.setString(3, EstadoToma.PENDIENTE.name());
            ps.setTimestamp(4, referencia);
            return ps.executeUpdate();
        }
    }

    private HistorialToma mapearFila(ResultSet rs) throws SQLException {
        HistorialToma toma = new HistorialToma();
        toma.setId(rs.getInt("id"));
        toma.setTratamientoId(rs.getInt("tratamiento_id"));
        toma.setFechaHoraProgramada(rs.getTimestamp("fecha_hora_programada"));
        toma.setFechaHoraReal(rs.getTimestamp("fecha_hora_real"));
        toma.setEstado(EstadoToma.desdeTexto(rs.getString("estado")));
        return toma;
    }
}