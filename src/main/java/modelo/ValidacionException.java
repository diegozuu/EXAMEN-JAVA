package modelo;

/**
 * Excepción de dominio para rechazar datos inválidos con mensajes claros (C7).
 */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
