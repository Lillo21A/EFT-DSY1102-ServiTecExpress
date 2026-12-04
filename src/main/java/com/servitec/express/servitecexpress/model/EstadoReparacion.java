package com.servitec.express.servitecexpress.model;

// Enumeración que garantiza el orden estricto de los estados del taller (C6)
public enum EstadoReparacion {
    RECIBIDO("Recibido"),
    PRESUPUESTADO("Presupuestado"),
    EN_REPARACION("En reparación"),
    RETIRADO("Retirado");

    private final String etiqueta;

    EstadoReparacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    // Avanza secuencialmente al siguiente estado válido
    public EstadoReparacion siguiente() {
        return switch (this) {
            case RECIBIDO -> PRESUPUESTADO;
            case PRESUPUESTADO -> EN_REPARACION;
            case EN_REPARACION, RETIRADO -> RETIRADO;
        };
    }

    public static EstadoReparacion desdeTexto(String texto) {
        for (EstadoReparacion e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return RECIBIDO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
