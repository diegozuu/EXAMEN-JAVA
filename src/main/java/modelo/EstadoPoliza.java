package modelo;

/**
 * Estado ordenado de una póliza (C6).
 * Orden: SOLICITUD -> ACTIVA -> CERRADA.
 */
public enum EstadoPoliza {
    SOLICITUD("Solicitud"),
    ACTIVA("Activa"),
    CERRADA("Cerrada");

    private final String etiqueta;

    EstadoPoliza(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimoEstado() {
        return this == CERRADA;
    }

    public EstadoPoliza siguienteEstado() {
        switch (this) {
            case SOLICITUD:
                return ACTIVA;
            case ACTIVA:
                return CERRADA;
            default:
                return null;
        }
    }

    public static EstadoPoliza desdeTexto(String texto) {
        if (texto == null) return SOLICITUD;
        String limpio = texto.trim();
        for (EstadoPoliza e : values()) {
            if (e.name().equalsIgnoreCase(limpio) || e.etiqueta.equalsIgnoreCase(limpio)) {
                return e;
            }
        }
        return SOLICITUD;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
