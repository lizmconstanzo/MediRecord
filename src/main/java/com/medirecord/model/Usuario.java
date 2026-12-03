package com.medirecord.model;

import java.sql.Timestamp;
import java.util.regex.Pattern;

public class Usuario extends Entidad {

    private static final long serialVersionUID = 1L;
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static final String ROL_USUARIO = "USER";

    private String nombre;
    private String correo;
    private String passwordHash;
    private String rol = ROL_USUARIO;
    private Timestamp creadoEn;

    public Usuario() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Timestamp getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(Timestamp creadoEn) {
        this.creadoEn = creadoEn;
    }

    @Override
    public String validar() {
        if (esVacio(nombre)) {
            return "El nombre es obligatorio.";
        }
        if (nombre.trim().length() > 100) {
            return "El nombre no puede superar los 100 caracteres.";
        }
        if (esVacio(correo)) {
            return "El correo es obligatorio.";
        }
        if (correo.trim().length() > 120 || !CORREO.matcher(correo.trim()).matches()) {
            return "El correo no es válido.";
        }
        return null;
    }
}
