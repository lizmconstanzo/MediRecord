package com.medirecord.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clase abstracta raíz de todas las entidades del dominio.
 *
 * Reúne lo que TODA entidad persistente comparte (identificador, igualdad por
 * identidad) y obliga a cada subclase a definir sus propias reglas de validación
 * mediante el método abstracto {@link #validar()} (polimorfismo).
 */
public abstract class Entidad implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;

    protected Entidad() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Una entidad aún no guardada en la base de datos no tiene id asignado. */
    public boolean esNueva() {
        return id <= 0;
    }

    /**
     * Valida las reglas de integridad propias de la entidad.
     *
     * @return mensaje del primer error encontrado, o {@code null} si es válida.
     */
    public abstract String validar();

    /** Utilidad para las subclases: texto nulo o en blanco. */
    protected static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Entidad otra = (Entidad) o;
        // Dos entidades nuevas (sin id) solo son iguales si son el mismo objeto.
        return !esNueva() && id == otra.id;
    }

    @Override
    public int hashCode() {
        return esNueva() ? System.identityHashCode(this) : Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + "]";
    }
}
