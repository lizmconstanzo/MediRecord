package com.medirecord.model;

/**
 * Entidad abstracta para los datos que pertenecen a un usuario concreto
 * (medicamentos, tratamientos). Centraliza el atributo {@code usuarioId} y la
 * regla común de propiedad; las subclases la completan en {@link #validar()}.
 */
public abstract class EntidadDeUsuario extends Entidad {

    private static final long serialVersionUID = 1L;

    private int usuarioId;

    protected EntidadDeUsuario() {
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    /** Indica si la entidad pertenece al usuario recibido. */
    public boolean perteneceA(int otroUsuarioId) {
        return usuarioId > 0 && usuarioId == otroUsuarioId;
    }

    /** Regla común: toda entidad de usuario debe tener un propietario. */
    protected String validarPropietario() {
        return usuarioId <= 0 ? "No se identificó el usuario propietario." : null;
    }
}
