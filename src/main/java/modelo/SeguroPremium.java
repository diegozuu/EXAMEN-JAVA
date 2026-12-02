package modelo;

/**
 * Subtipo Seguro Premium (C1, C2).
 * Datos propios:
 * - coberturaInternacional (boolean)
 * - montoReembolsoAnualUF (50 a 1000 UF)
 */
public class SeguroPremium extends Seguro {
    private boolean coberturaInternacional;
    private int montoReembolsoAnualUF;

    public SeguroPremium(int id, String codigo, Cliente cliente,
                         String descripcionGeneral, String descripcionDetallada,
                         double porcentajeCobertura, EstadoPoliza estado,
                         boolean coberturaInternacional, int montoReembolsoAnualUF) throws ValidacionException {
        super(id, codigo, cliente, descripcionGeneral, descripcionDetallada, porcentajeCobertura, estado);
        this.coberturaInternacional = coberturaInternacional;
        setMontoReembolsoAnualUF(montoReembolsoAnualUF);
    }

    @Override
    public TipoSeguro getTipoSeguro() {
        return TipoSeguro.PREMIUM;
    }

    @Override
    protected double calcularPrimaBaseSubtipo() {
        double prima = 55000.0 + (montoReembolsoAnualUF * 45.0);
        if (coberturaInternacional) {
            prima += 15000.0;
        }
        return prima;
    }

    public boolean isCoberturaInternacional() { return coberturaInternacional; }
    public void setCoberturaInternacional(boolean coberturaInternacional) { this.coberturaInternacional = coberturaInternacional; }

    public int getMontoReembolsoAnualUF() { return montoReembolsoAnualUF; }
    public void setMontoReembolsoAnualUF(int montoReembolsoAnualUF) throws ValidacionException {
        if (montoReembolsoAnualUF < 50 || montoReembolsoAnualUF > 1000) {
            throw new ValidacionException("El tope de reembolso anual (Premium) debe estar entre 50 y 1000 UF.");
        }
        this.montoReembolsoAnualUF = montoReembolsoAnualUF;
    }
}
