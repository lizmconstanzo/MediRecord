package com.medirecord.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.medirecord.model.Entidad;
import com.medirecord.util.ConexionDB;

/**
 * Clase abstracta base de todos los DAO.
 *
 * Implementa una sola vez el "esqueleto" JDBC (abrir conexión, preparar la
 * consulta, asignar parámetros, ejecutar, cerrar recursos y registrar errores)
 * y delega en las subclases únicamente lo que cambia: cómo convertir una fila
 * en un objeto, {@link #mapear(ResultSet)} (patrón Template Method).
 *
 * @param <T> tipo de entidad que gestiona el DAO.
 */
public abstract class BaseDAO<T extends Entidad> {

    /** Asigna los parámetros {@code ?} de un {@link PreparedStatement}. */
    @FunctionalInterface
    protected interface Parametros {
        void asignar(PreparedStatement ps) throws SQLException;
    }

    /** Sin parámetros. */
    protected static final Parametros SIN_PARAMETROS = ps -> { };

    protected final Logger log = Logger.getLogger(getClass().getName());

    /** Convierte la fila actual del {@link ResultSet} en una entidad. */
    protected abstract T mapear(ResultSet rs) throws SQLException;

    /** Ejecuta un SELECT y devuelve la primera fila, o {@code null} si no hay o hubo error. */
    protected T buscarUno(String sql, Parametros parametros) {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            parametros.asignar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "Error en consulta: " + sql, e);
            return null;
        }
    }

    /** Ejecuta un SELECT y devuelve todas las filas mapeadas (lista vacía si hubo error). */
    protected List<T> listar(String sql, Parametros parametros) {
        List<T> resultado = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            parametros.asignar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "Error en consulta: " + sql, e);
        }
        return resultado;
    }

    /** Ejecuta INSERT/UPDATE/DELETE y devuelve las filas afectadas; propaga la excepción. */
    protected int ejecutarSql(String sql, Parametros parametros) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            parametros.asignar(ps);
            return ps.executeUpdate();
        }
    }

    /** Igual que {@link #ejecutarSql} pero registra el error y devuelve {@code false} si falla. */
    protected boolean ejecutar(String sql, Parametros parametros) {
        try {
            return ejecutarSql(sql, parametros) > 0;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "Error al ejecutar: " + sql, e);
            return false;
        }
    }
}
