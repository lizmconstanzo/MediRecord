package com.medirecord.service;

import com.medirecord.dao.UsuarioDAO;
import com.medirecord.model.Usuario;
import com.medirecord.util.PasswordUtil;

public class UsuarioService extends BaseService<Usuario> {

    static final int LONGITUD_MIN_PASSWORD = 8;
    private static final int LONGITUD_MAX_PASSWORD = 72; // límite real de BCrypt

    private final UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this(new UsuarioDAO());
    }

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Registra un usuario nuevo.
     *
     * @return {@code null} si se registró, o el mensaje de error.
     */
    public String registrar(String nombre, String correo, String password) {
        if (esVacio(nombre) || esVacio(correo) || esVacio(password)) {
            return "Todos los campos son obligatorios.";
        }
        if (password.length() < LONGITUD_MIN_PASSWORD) {
            return "La contraseña debe tener al menos " + LONGITUD_MIN_PASSWORD + " caracteres.";
        }
        if (password.length() > LONGITUD_MAX_PASSWORD) {
            return "La contraseña no puede superar los " + LONGITUD_MAX_PASSWORD + " caracteres.";
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(normalizarCorreo(correo));
        usuario.setPasswordHash(PasswordUtil.encriptar(password));
        usuario.setRol(Usuario.ROL_USUARIO);
        return guardar(usuario, false);
    }

    /**
     * Verifica las credenciales.
     *
     * @return el usuario (sin hash de contraseña) o {@code null} si son incorrectas.
     */
    public Usuario autenticar(String correo, String password) {
        if (esVacio(correo) || password == null || password.isEmpty()) {
            return null;
        }
        Usuario usuario = usuarioDAO.buscarPorCorreo(normalizarCorreo(correo));
        if (usuario == null || !PasswordUtil.verificar(password, usuario.getPasswordHash())) {
            return null;
        }
        usuario.setPasswordHash(null); // el hash nunca debe viajar a la sesión
        return usuario;
    }

    @Override
    protected String validarNegocio(Usuario usuario, boolean esActualizacion) {
        if (!esActualizacion && usuarioDAO.buscarPorCorreo(usuario.getCorreo()) != null) {
            return "Este correo ya está registrado.";
        }
        return null;
    }

    @Override
    protected boolean persistir(Usuario usuario, boolean esActualizacion) {
        return usuarioDAO.registrar(usuario);
    }

    @Override
    protected String mensajeErrorPersistencia(boolean esActualizacion) {
        return "No se pudo registrar el usuario.";
    }

    private static String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }
}
