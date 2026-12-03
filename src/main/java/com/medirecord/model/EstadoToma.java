package com.medirecord.model;

public enum EstadoToma {
    PENDIENTE,
    TOMADA,
    OMITIDA
}
package com.medirecord.model;

/** Estados posibles de una toma programada (columna {@code historial_tomas.estado}). */
public enum EstadoToma {
    PENDIENTE,
    TOMADA,
    OMITIDA;

    /** Convierte el texto guardado en BD; ante un valor desconocido devuelve PENDIENTE. */
    public static EstadoToma desdeTexto(String texto) {
        if (texto == null) {
            return PENDIENTE;
        }
        try {
            return valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDIENTE;
        }
    }
}
S