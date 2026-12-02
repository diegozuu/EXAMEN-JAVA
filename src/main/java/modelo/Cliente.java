package modelo;

/**
 * Entidad relacionada (C4): Cliente titular de una o más pólizas (relación 1:N).
 */
public class Cliente {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente() {
    }

    public Cliente(int id, String rut, String nombreCompleto, String telefono, String correo) {
        this.id = id;
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
