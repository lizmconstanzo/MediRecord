package com.medirecord.service;

import com.medirecord.model.Entidad;

/**
 * Clase abstracta base de la capa de servicio.
 *
 * Define el flujo común "validar la entidad y, si es correcta, persistirla"
 * (Template Method) y las convenciones compartidas: los servicios devuelven
 * {@code null} cuando la operación tuvo éxito o un mensaje de error en caso contrario.
 *
 * @param <T> entidad con la que trabaja el servicio.
 */
public abstract class BaseService<T extends Entidad> {

    /** Reglas de negocio adicionales a {@link Entidad#validar()}; {@code null} si no hay error. */
    protected abstract String validarNegocio(T entidad, boolean esActualizacion);

    /** Persiste la entidad; devuelve true si se guardó. */
    protected abstract boolean persistir(T entidad, boolean esActualizacion);

    /** Mensaje mostrado si falla la persistencia. */
    protected abstract String mensajeErrorPersistencia(boolean esActualizacion);

    /**
     * Método plantilla: valida (entidad + negocio) y persiste.
     *
     * @return {@code null} si todo salió bien, o el mensaje de error.
     */
    protected final String guardar(T entidad, boolean esActualizacion) {
        if (entidad == null) {
            return "Los datos son obligatorios.";
        }
        if (esActualizacion && entidad.esNueva()) {
            return "El identificador no es válido.";
        }
        String error = entidad.validar();
        if (error == null) {
            error = validarNegocio(entidad, esActualizacion);
        }
        if (error != null) {
            return error;
        }
        return persistir(entidad, esActualizacion) ? null : mensajeErrorPersistencia(esActualizacion);
    }

    protected static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
