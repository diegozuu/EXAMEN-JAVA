package modelo;

/**
 * Subtipo Seguro Normal (C1, C2).
 * Datos propios:
 * - cantidadEspecialidades (1 a 10 especialidades)
 * - incluyeUrgenciaDental (boolean)
 */
public class SeguroNormal extends Seguro {
    private int cantidadEspecialidades;
    private boolean incluyeUrgenciaDental;

    public SeguroNormal(int id, String codigo, Cliente cliente,
                        String descripcionGeneral, String descripcionDetallada,
                        double porcentajeCobertura, EstadoPoliza estado,
                        int cantidadEspecialidades, boolean incluyeUrgenciaDental) throws ValidacionException {
        super(id, codigo, cliente, descripcionGeneral, descripcionDetallada, porcentajeCobertura, estado);
        setCantidadEspecialidades(cantidadEspecialidades);
        this.incluyeUrgenciaDental = incluyeUrgenciaDental;
    }

    @Override
    public TipoSeguro getTipoSeguro() {
        return TipoSeguro.NORMAL;
    }

    @Override
    protected double calcularPrimaBaseSubtipo() {
        double prima = 32000.0 + (cantidadEspecialidades * 2500.0);
        if (incluyeUrgenciaDental) {
            prima += 6500.0;
        }
        return prima;
    }

    public int getCantidadEspecialidades() { return cantidadEspecialidades; }
    public void setCantidadEspecialidades(int cantidadEspecialidades) throws ValidacionException {
        if (cantidadEspecialidades < 1 || cantidadEspecialidades > 10) {
            throw new ValidacionException("La cantidad de especialidades (Normal) debe estar entre 1 y 10.");
        }
        this.cantidadEspecialidades = cantidadEspecialidades;
    }

    public boolean isIncluyeUrgenciaDental() { return incluyeUrgenciaDental; }
    public void setIncluyeUrgenciaDental(boolean incluyeUrgenciaDental) { this.incluyeUrgenciaDental = incluyeUrgenciaDental; }
}
