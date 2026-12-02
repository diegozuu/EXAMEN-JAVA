package modelo;

/**
 * Clase abstracta base que representa una póliza de seguro médico (C1).
 * Implementa CalculablePrima (C3) y define atributos comunes, código único (C5) y estado ordenado (C6).
 */
public abstract class Seguro implements CalculablePrima {
    private int id;
    private final String codigo; // Inmutable una vez creado (C5): formato POL-000000
    private Cliente cliente;     // Entidad relacionada 1:N (C4)
    private String descripcionGeneral;
    private String descripcionDetallada;
    private double porcentajeCobertura;
    private EstadoPoliza estado; // Lista cerrada ordenada (C6)
    private double factorDescuento;

    protected Seguro(int id, String codigo, Cliente cliente,
                     String descripcionGeneral, String descripcionDetallada,
                     double porcentajeCobertura, EstadoPoliza estado) throws ValidacionException {
        validarCodigo(codigo);
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente válido a la póliza.");
        }
        if (descripcionGeneral == null || descripcionGeneral.trim().isEmpty()) {
            throw new ValidacionException("La descripción general es obligatoria.");
        }
        if (descripcionDetallada == null || descripcionDetallada.trim().isEmpty()) {
            throw new ValidacionException("La descripción detallada es obligatoria.");
        }
        if (porcentajeCobertura <= 0 || porcentajeCobertura > 100) {
            throw new ValidacionException("El porcentaje de cobertura debe estar entre 1% y 100%.");
        }
        this.id = id;
        this.codigo = codigo.trim().toUpperCase();
        this.cliente = cliente;
        this.descripcionGeneral = descripcionGeneral.trim();
        this.descripcionDetallada = descripcionDetallada.trim();
        this.porcentajeCobertura = porcentajeCobertura;
        this.estado = (estado != null) ? estado : EstadoPoliza.SOLICITUD;
        this.factorDescuento = 1.0;
    }

    public static void validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^POL-[0-9]{6}$")) {
            throw new ValidacionException("El código debe respetar el formato POL-000000 (ej: POL-100201).");
        }
    }

    public abstract TipoSeguro getTipoSeguro();

    /**
     * Regla base de cálculo polimórfico de cada subtipo antes de descuentos (C2).
     */
    protected abstract double calcularPrimaBaseSubtipo();

    @Override
    public double calcularPrimaMensual() {
        return Math.round(calcularPrimaBaseSubtipo() * factorDescuento);
    }

    @Override
    public boolean estaVigente() {
        return estado == EstadoPoliza.ACTIVA;
    }

    @Override
    public String obtenerResumenCobertura() {
        return getTipoSeguro().getEtiqueta() + " (" + (int) porcentajeCobertura + "% cobertura) - Prima: $" + (long) calcularPrimaMensual();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public String getDescripcionGeneral() { return descripcionGeneral; }
    public void setDescripcionGeneral(String descripcionGeneral) throws ValidacionException {
        if (descripcionGeneral == null || descripcionGeneral.trim().isEmpty()) {
            throw new ValidacionException("La descripción general no puede quedar vacía.");
        }
        this.descripcionGeneral = descripcionGeneral.trim();
    }

    public String getDescripcionDetallada() { return descripcionDetallada; }
    public void setDescripcionDetallada(String descripcionDetallada) throws ValidacionException {
        if (descripcionDetallada == null || descripcionDetallada.trim().isEmpty()) {
            throw new ValidacionException("La descripción detallada no puede quedar vacía.");
        }
        this.descripcionDetallada = descripcionDetallada.trim();
    }

    public double getPorcentajeCobertura() { return porcentajeCobertura; }
    public void setPorcentajeCobertura(double porcentajeCobertura) throws ValidacionException {
        if (porcentajeCobertura <= 0 || porcentajeCobertura > 100) {
            throw new ValidacionException("El porcentaje de cobertura debe estar entre 1% y 100%.");
        }
        this.porcentajeCobertura = porcentajeCobertura;
    }

    public EstadoPoliza getEstado() { return estado; }
    public void setEstado(EstadoPoliza estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    public double getFactorDescuento() { return factorDescuento; }
    public void setFactorDescuento(double factorDescuento) { this.factorDescuento = factorDescuento; }

    @Override
    public String toString() {
        return codigo + " [" + getTipoSeguro().getEtiqueta() + "] - " + cliente.getNombreCompleto();
    }
}
