
package com.medirecord.dao;

import com.medirecord.model.Usuario;
import com.medirecord.util.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

public boolean registrar(Usuario usuario) {

String sql = "INSERT INTO usuarios (nombre, correo, password_hash, rol) VALUES (?, ?, ?, ?)";

try (Connection conn = ConexionDB.getConnection();
PreparedStatement stmt = conn.prepareStatement(sql)) {

stmt.setString(1, usuario.getNombre());
stmt.setString(2, usuario.getCorreo());
stmt.setString(3, usuario.getPasswordHash());
stmt.setString(4, usuario.getRol());

return stmt.executeUpdate() > 0;

} catch (SQLException e) {
System.out.println("Error al registrar usuario: " + e.getMessage());
return false;
}
}

public Usuario buscarPorCorreo(String correo) {

String sql = "SELECT * FROM usuarios WHERE correo = ?";

try (Connection conn = ConexionDB.getConnection();
PreparedStatement stmt = conn.prepareStatement(sql)) {

stmt.setString(1, correo);

try (ResultSet rs = stmt.executeQuery()) {

if (rs.next()) {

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

} catch (SQLException e) {
System.out.println("Error al buscar usuario: " + e.getMessage());
}

return null;
}
}
