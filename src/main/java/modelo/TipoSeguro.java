package modelo;

/**
 * Tipos de pólizas de seguro médico disponibles (lista cerrada).
 */
public enum TipoSeguro {
    BASICO("Seguro Básico"),
    NORMAL("Seguro Normal"),
    PREMIUM("Seguro Premium");

    private final String etiqueta;

    TipoSeguro(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoSeguro desdeTexto(String texto) {
        if (texto == null) return null;
        String t = texto.trim();
        for (TipoSeguro tipo : values()) {
            if (tipo.name().equalsIgnoreCase(t) || tipo.etiqueta.equalsIgnoreCase(t)) {
                return tipo;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
