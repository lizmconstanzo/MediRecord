package com.medirecord.dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;

import com.medirecord.model.Medicamento;

public class MedicamentoDAO extends BaseDAO<Medicamento> {

    private static final String COLUMNAS =
            "id, usuario_id, nombre, dosis, presentacion, stock_actual, fecha_vencimiento";

    // Guardar un nuevo medicamento en MySQL
    public boolean insertar(Medicamento med) {
        String sql = "INSERT INTO medicamentos "
                   + "(usuario_id, nombre, dosis, presentacion, stock_actual, fecha_vencimiento) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        return ejecutar(sql, ps -> {
            ps.setInt(1, med.getUsuarioId());
            ps.setString(2, med.getNombre());
            ps.setString(3, med.getDosis());
            ps.setString(4, med.getPresentacion());
            ps.setInt(5, med.getStockActual());
            asignarFecha(ps, 6, med.getFechaVencimiento());
        });
    }

    // Consultar todos los medicamentos de un usuario específico
    public List<Medicamento> listarPorUsuario(int usuarioId) {
        String sql = "SELECT " + COLUMNAS + " FROM medicamentos WHERE usuario_id = ? ORDER BY nombre ASC";
        return listar(sql, ps -> ps.setInt(1, usuarioId));
    }

    // Actualizar un medicamento existente (solo si pertenece al usuario)
    public boolean actualizar(Medicamento med) {
        String sql = "UPDATE medicamentos "
                   + "SET nombre = ?, dosis = ?, presentacion = ?, stock_actual = ?, fecha_vencimiento = ? "
                   + "WHERE id = ? AND usuario_id = ?";
        return ejecutar(sql, ps -> {
            ps.setString(1, med.getNombre());
            ps.setString(2, med.getDosis());
            ps.setString(3, med.getPresentacion());
            ps.setInt(4, med.getStockActual());
            asignarFecha(ps, 5, med.getFechaVencimiento());
            ps.setInt(6, med.getId());
            ps.setInt(7, med.getUsuarioId());
        });
    }

    // Buscar un medicamento por ID y usuario (evita acceder a datos de otro usuario)
    public Medicamento buscarPorId(int id, int usuarioId) {
        String sql = "SELECT " + COLUMNAS + " FROM medicamentos WHERE id = ? AND usuario_id = ?";
        return buscarUno(sql, ps -> {
            ps.setInt(1, id);
            ps.setInt(2, usuarioId);
        });
    }

    // Eliminar un medicamento por ID y usuario
    public boolean eliminar(int id, int usuarioId) throws SQLIntegrityConstraintViolationException {
        String sql = "DELETE FROM medicamentos WHERE id = ? AND usuario_id = ?";
        try {
            return ejecutarSql(sql, ps -> {
                ps.setInt(1, id);
                ps.setInt(2, usuarioId);
            }) > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            log.log(Level.INFO, "No se puede eliminar el medicamento por restricción de FK", e);
            throw e;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "Error al eliminar medicamento", e);
            return false;
        }
    }

    @Override
    protected Medicamento mapear(ResultSet rs) throws SQLException {
        Medicamento med = new Medicamento();
        med.setId(rs.getInt("id"));
        med.setUsuarioId(rs.getInt("usuario_id"));
        med.setNombre(rs.getString("nombre"));
        med.setDosis(rs.getString("dosis"));
        med.setPresentacion(rs.getString("presentacion"));
        med.setStockActual(rs.getInt("stock_actual"));
        Date fecha = rs.getDate("fecha_vencimiento");
        med.setFechaVencimiento(fecha == null ? null : fecha.toLocalDate());
        return med;
    }

    private static void asignarFecha(java.sql.PreparedStatement ps, int indice, LocalDate fecha)
            throws SQLException {
        if (fecha == null) {
            ps.setNull(indice, Types.DATE);
        } else {
            ps.setDate(indice, Date.valueOf(fecha));
        }
    }
}
