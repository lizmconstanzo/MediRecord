package com.medirecord.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.List;

import com.medirecord.model.Tratamiento;
import com.medirecord.util.ConexionDB;

public class TratamientoDAO extends BaseDAO<Tratamiento> {

    private static final String SQL_LISTAR_POR_USUARIO =
            "SELECT id, usuario_id, medicamento_id, frecuencia_horas, hora_inicio, fecha_inicio, fecha_fin, activo " +
            "FROM tratamientos WHERE usuario_id = ? ORDER BY activo DESC, fecha_inicio DESC, id DESC";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id, usuario_id, medicamento_id, frecuencia_horas, hora_inicio, fecha_inicio, fecha_fin, activo " +
            "FROM tratamientos WHERE id = ? AND usuario_id = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO tratamientos (usuario_id, medicamento_id, frecuencia_horas, hora_inicio, fecha_inicio, fecha_fin, activo) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE tratamientos SET medicamento_id = ?, frecuencia_horas = ?, hora_inicio = ?, fecha_inicio = ?, fecha_fin = ?, activo = ? " +
            "WHERE id = ? AND usuario_id = ?";

    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE tratamientos SET activo = ? WHERE id = ? AND usuario_id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM tratamientos WHERE id = ? AND usuario_id = ?";

    public TratamientoDAO() {
        super();
    }

    @Override
    protected Tratamiento mapear(ResultSet rs) throws SQLException {
        Tratamiento t = new Tratamiento();
        t.setId(rs.getInt("id"));
        t.setUsuarioId(rs.getInt("usuario_id"));
        t.setMedicamentoId(rs.getInt("medicamento_id"));
        t.setFrecuenciaHoras(rs.getInt("frecuencia_horas"));

        Time horaInicio = rs.getTime("hora_inicio");
        if (horaInicio != null) {
            t.setHoraInicio(horaInicio.toLocalTime());
        }

        Date fechaInicio = rs.getDate("fecha_inicio");
        if (fechaInicio != null) {
            t.setFechaInicio(fechaInicio.toLocalDate());
        }

        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null) {
            t.setFechaFin(fechaFin.toLocalDate());
        }

        t.setActivo(rs.getBoolean("activo"));
        return t;
    }

    public List<Tratamiento> listarPorUsuario(int usuarioId) {
        return super.listar(SQL_LISTAR_POR_USUARIO, ps -> ps.setInt(1, usuarioId));
    }

    public Tratamiento buscarPorId(int id, int usuarioId) {
        return super.buscarUno(SQL_BUSCAR_POR_ID, ps -> {
            ps.setInt(1, id);
            ps.setInt(2, usuarioId);
        });
    }

    public boolean insertar(Tratamiento tratamiento) {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametrosEscritura(ps, tratamiento, false);
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        tratamiento.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            log.log(java.util.logging.Level.SEVERE, "Error al insertar tratamiento", e);
            return false;
        }
    }

    public boolean actualizar(Tratamiento tratamiento) {
        return super.ejecutar(SQL_ACTUALIZAR, ps -> asignarParametrosEscritura(ps, tratamiento, true));
    }

    public boolean cambiarEstadoActivo(int id, int usuarioId, boolean activo) {
        return super.ejecutar(SQL_CAMBIAR_ESTADO, ps -> {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.setInt(3, usuarioId);
        });
    }

    public boolean eliminar(int id, int usuarioId) {
        return super.ejecutar(SQL_ELIMINAR, ps -> {
            ps.setInt(1, id);
            ps.setInt(2, usuarioId);
        });
    }

    private void asignarParametrosEscritura(PreparedStatement ps, Tratamiento tratamiento, boolean esActualizacion)
            throws SQLException {
        if (!esActualizacion) {
            ps.setInt(1, tratamiento.getUsuarioId());
            ps.setInt(2, tratamiento.getMedicamentoId());
            ps.setInt(3, tratamiento.getFrecuenciaHoras());
            ps.setTime(4, Time.valueOf(tratamiento.getHoraInicio()));
            ps.setDate(5, Date.valueOf(tratamiento.getFechaInicio()));
            if (tratamiento.getFechaFin() != null) {
                ps.setDate(6, Date.valueOf(tratamiento.getFechaFin()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            ps.setBoolean(7, tratamiento.isActivo());
        } else {
            ps.setInt(1, tratamiento.getMedicamentoId());
            ps.setInt(2, tratamiento.getFrecuenciaHoras());
            ps.setTime(3, Time.valueOf(tratamiento.getHoraInicio()));
            ps.setDate(4, Date.valueOf(tratamiento.getFechaInicio()));
            if (tratamiento.getFechaFin() != null) {
                ps.setDate(5, Date.valueOf(tratamiento.getFechaFin()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setBoolean(6, tratamiento.isActivo());
            ps.setInt(7, tratamiento.getId());
            ps.setInt(8, tratamiento.getUsuarioId());
        }
    }
}