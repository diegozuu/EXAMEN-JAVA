package modelo;

/**
 * Contrato de comportamiento común para el cálculo de prima y vigencia de pólizas (C3).
 */
public interface CalculablePrima {
    double calcularPrimaMensual();
    String obtenerResumenCobertura();
    boolean estaVigente();
}
