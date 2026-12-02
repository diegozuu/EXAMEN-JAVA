package modelo;

/**
 * Subtipo Seguro Básico (C1, C2).
 * Datos propios:
 * - topeConsultasAnuales (1 a 12 consultas)
 * - copagoFijoConsulta ($2.000 a $15.000)
 */
public class SeguroBasico extends Seguro {
    private int topeConsultasAnuales;
    private double copagoFijoConsulta;

    public SeguroBasico(int id, String codigo, Cliente cliente,
                        String descripcionGeneral, String descripcionDetallada,
                        double porcentajeCobertura, EstadoPoliza estado,
                        int topeConsultasAnuales, double copagoFijoConsulta) throws ValidacionException {
        super(id, codigo, cliente, descripcionGeneral, descripcionDetallada, porcentajeCobertura, estado);
        setTopeConsultasAnuales(topeConsultasAnuales);
        setCopagoFijoConsulta(copagoFijoConsulta);
    }

    @Override
    public TipoSeguro getTipoSeguro() {
        return TipoSeguro.BASICO;
    }

    @Override
    protected double calcularPrimaBaseSubtipo() {
        double prima = 18000.0 + (topeConsultasAnuales * 1200.0) - (copagoFijoConsulta * 0.20);
        return Math.max(12000.0, prima);
    }

    public int getTopeConsultasAnuales() { return topeConsultasAnuales; }
    public void setTopeConsultasAnuales(int topeConsultasAnuales) throws ValidacionException {
        if (topeConsultasAnuales < 1 || topeConsultasAnuales > 12) {
            throw new ValidacionException("El tope de consultas anuales (Básico) debe estar entre 1 y 12.");
        }
        this.topeConsultasAnuales = topeConsultasAnuales;
    }

    public double getCopagoFijoConsulta() { return copagoFijoConsulta; }
    public void setCopagoFijoConsulta(double copagoFijoConsulta) throws ValidacionException {
        if (copagoFijoConsulta < 2000 || copagoFijoConsulta > 15000) {
            throw new ValidacionException("El copago fijo por consulta (Básico) debe estar entre $2.000 y $15.000.");
        }
        this.copagoFijoConsulta = copagoFijoConsulta;
    }
}
