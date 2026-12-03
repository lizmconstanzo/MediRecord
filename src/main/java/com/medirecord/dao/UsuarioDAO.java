package com.medirecord.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.medirecord.model.Usuario;

public class UsuarioDAO extends BaseDAO<Usuario> {

    public boolean registrar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nombre, correo, password_hash, rol) VALUES (?, ?, ?, ?)";
        return ejecutar(sql, ps -> {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getPasswordHash());
            ps.setString(4, usuario.getRol());
        });
    }

    public Usuario buscarPorCorreo(String correo) {
        String sql = "SELECT id, nombre, correo, password_hash, rol, creado_en FROM usuarios WHERE correo = ?";
        return buscarUno(sql, ps -> ps.setString(1, correo));
    }

    @Override
    protected Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setCorreo(rs.getString("correo"));
        usuario.setPasswordHash(rs.getString("password_hash"));
        usuario.setRol(rs.getString("rol"));
        usuario.setCreadoEn(rs.getTimestamp("creado_en"));
        return usuario;
    }
}

