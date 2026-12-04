package controlador;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DAO.ClienteDAO;
import DAO.ClienteDAOImpl;
import DAO.PolizaDAO;
import DAO.PolizaDAOImpl;
import modelo.*;

/**
 * Controlador principal: validaciones de negocio (C5, C6, C7) y reglas R1-R4.
 * La persistencia MySQL (RF8) se delega en los DAO ({@link ClienteDAO} y {@link PolizaDAO}).
 */
public class ControladorSeguros {

    public static final int MAX_POLIZAS_POR_CLIENTE = 5;   // R2
    public static final int MAX_ACTIVAS_POR_TIPO = 20;     // R3
    private boolean aplicarReglaR1AvanceEstricto = false;
    private boolean aplicarReglaR2LimiteCliente = false;
    private boolean aplicarReglaR3CapacidadTipo = false;
    private boolean aplicarReglaR4DescuentoCantidad = false;

    private final ClienteDAO clienteDAO;
    private final PolizaDAO polizaDAO;

    /** Usa las implementaciones JDBC por defecto. */
    public ControladorSeguros() {
        this(new ClienteDAOImpl(), new PolizaDAOImpl());
    }

    /** Permite inyectar otros DAO (por ejemplo, simulados en pruebas). */
    public ControladorSeguros(ClienteDAO clienteDAO, PolizaDAO polizaDAO) {
        this.clienteDAO = clienteDAO;
        this.polizaDAO = polizaDAO;
    }

    public void setAplicarReglaR1AvanceEstricto(boolean v) { this.aplicarReglaR1AvanceEstricto = v; }
    public void setAplicarReglaR2LimiteCliente(boolean v) { this.aplicarReglaR2LimiteCliente = v; }
    public void setAplicarReglaR3CapacidadTipo(boolean v) { this.aplicarReglaR3CapacidadTipo = v; }
    public void setAplicarReglaR4DescuentoCantidad(boolean v) { this.aplicarReglaR4DescuentoCantidad = v; }

    public boolean isAplicarReglaR1AvanceEstricto() { return aplicarReglaR1AvanceEstricto; }
    public boolean isAplicarReglaR2LimiteCliente() { return aplicarReglaR2LimiteCliente; }
    public boolean isAplicarReglaR3CapacidadTipo() { return aplicarReglaR3CapacidadTipo; }
    public boolean isAplicarReglaR4DescuentoCantidad() { return aplicarReglaR4DescuentoCantidad; }

    // ------------------------------------------------------------------
    // Clientes
    // ------------------------------------------------------------------

    public void validarDatosCliente(String rut, String nombre, String telefono, String correo) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del cliente es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches("^[0-9]{1,2}\\.?[0-9]{3}\\.?[0-9]{3}-[0-9K]$")) {
            throw new ValidacionException("El RUT debe tener formato válido (ej: 15.482.910-3 o 15482910-3).");
        }
        if (nombre == null || nombre.trim().length() < 3) {
            throw new ValidacionException("El nombre completo del cliente es obligatorio (mínimo 3 caracteres).");
        }
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new ValidacionException("El teléfono del cliente debe contener exactamente 9 dígitos numéricos (ej: 987654321).");
        }
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacionException("El correo electrónico del cliente no tiene un formato válido.");
        }
    }

    /**
     * Si el RUT ya existe en la base de datos, asocia ese cliente existente (relación 1:N);
     * si no existe, lo registra y devuelve el nuevo cliente.
     */
    public Cliente obtenerORegistrarCliente(String rut, String nombre, String telefono, String correo) throws ValidacionException, SQLException {
        validarDatosCliente(rut, nombre, telefono, correo);
        String rutNormalizado = normalizarRut(rut);

        Cliente existente = clienteDAO.buscarPorRut(rutNormalizado);
        if (existente != null) {
            return existente;
        }

        Cliente nuevo = new Cliente(0, rutNormalizado, nombre.trim(), telefono.trim(), correo.trim().toLowerCase());
        return clienteDAO.insertar(nuevo);
    }

    public Cliente actualizarCliente(int clienteId, String rut, String nombre, String telefono, String correo) throws ValidacionException, SQLException {
        validarDatosCliente(rut, nombre, telefono, correo);
        String rutNormalizado = normalizarRut(rut);

        Cliente otroConMismoRut = clienteDAO.buscarPorRut(rutNormalizado);
        if (otroConMismoRut != null && otroConMismoRut.getId() != clienteId) {
            throw new ValidacionException("Ya existe otro cliente registrado con el RUT " + rutNormalizado + ".");
        }

        Cliente actualizado = new Cliente(clienteId, rutNormalizado, nombre.trim(), telefono.trim(), correo.trim().toLowerCase());
        clienteDAO.actualizar(actualizado);
        return actualizado;
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) return null;
        return clienteDAO.buscarPorRut(normalizarRut(rut));
    }

    public List<Cliente> listarClientes() {
        try {
            return clienteDAO.listarTodos();
        } catch (SQLException e) {
            System.err.println("Error al listar clientes: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    private String normalizarRut(String rut) {
        String limpio = rut.trim().toUpperCase().replace(".", "");
        int guion = limpio.indexOf('-');
        if (guion <= 0) return limpio;
        String cuerpo = limpio.substring(0, guion);
        String dv = limpio.substring(guion);
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            sb.insert(0, cuerpo.charAt(i));
            count++;
            if (count == 3 && i > 0) {
                sb.insert(0, '.');
                count = 0;
            }
        }
        return sb.toString() + dv;
    }

    // ------------------------------------------------------------------
    // Pólizas
    // ------------------------------------------------------------------

    public boolean existeCodigoPoliza(String codigo) throws SQLException {
        return polizaDAO.existeCodigo(codigo.trim().toUpperCase());
    }

    public boolean existeCodigoPolizaEnOtroRegistro(String codigo, int idExcluir) throws SQLException {
        return polizaDAO.existeCodigoEnOtroRegistro(codigo.trim().toUpperCase(), idExcluir);
    }

    public String sugerirSiguienteCodigo() {
        try {
            String ultimo = polizaDAO.obtenerUltimoCodigo();
            if (ultimo != null && ultimo.matches("^POL-[0-9]{6}$")) {
                int num = Integer.parseInt(ultimo.substring(4)) + 1;
                return String.format("POL-%06d", num);
            }
        } catch (Exception ignored) {
        }
        return "POL-100104";
    }

    public void registrarPoliza(Seguro poliza) throws ValidacionException, SQLException {
        if (poliza == null) {
            throw new ValidacionException("Datos de póliza inválidos.");
        }
        if (existeCodigoPoliza(poliza.getCodigo())) {
            throw new ValidacionException("El código " + poliza.getCodigo() + " ya existe. El código de póliza no puede repetirse.");
        }
        poliza.setEstado(EstadoPoliza.SOLICITUD);

        if (aplicarReglaR2LimiteCliente) {
            int actuales = polizaDAO.contarPorCliente(poliza.getCliente().getId());
            if (actuales >= MAX_POLIZAS_POR_CLIENTE) {
                throw new ValidacionException("Regla R2: El cliente ya alcanzó el máximo permitido de " + MAX_POLIZAS_POR_CLIENTE + " pólizas.");
            }
        }
        if (aplicarReglaR3CapacidadTipo) {
            int vigentesTipo = polizaDAO.contarNoCerradasPorTipo(poliza.getTipoSeguro());
            if (vigentesTipo >= MAX_ACTIVAS_POR_TIPO) {
                throw new ValidacionException("Regla R3: Se alcanzó la capacidad máxima de " + MAX_ACTIVAS_POR_TIPO + " pólizas activas/en solicitud para " + poliza.getTipoSeguro().getEtiqueta() + ".");
            }
        }

        polizaDAO.insertar(poliza);
        recalcularDescuentosSiAplica();
    }

    public void actualizarPoliza(Seguro polizaEditada, EstadoPoliza estadoAnterior) throws ValidacionException, SQLException {
        if (polizaEditada == null) {
            throw new ValidacionException("No se recibió la póliza a actualizar.");
        }

        if (existeCodigoPolizaEnOtroRegistro(polizaEditada.getCodigo(), polizaEditada.getId())) {
            throw new ValidacionException("Ya existe otra póliza registrada con el código " + polizaEditada.getCodigo() + ".");
        }

        if (aplicarReglaR1AvanceEstricto) {
            if (estadoAnterior != null && estadoAnterior.esUltimoEstado()) {
                throw new ValidacionException("Regla R1: Una póliza en estado Cerrada no puede editarse.");
            }
            if (estadoAnterior != null && polizaEditada.getEstado() != estadoAnterior) {
                EstadoPoliza esperado = estadoAnterior.siguienteEstado();
                if (polizaEditada.getEstado() != esperado) {
                    throw new ValidacionException("Regla R1: El estado solo puede avanzar de " + estadoAnterior + " a " + esperado + ".");
                }
            }
        }

        int filas = polizaDAO.actualizar(polizaEditada);
        if (filas == 0) {
            throw new ValidacionException("No se encontró la póliza con ID " + polizaEditada.getId() + ".");
        }
        recalcularDescuentosSiAplica();
    }

    public void eliminarPoliza(Seguro poliza) throws ValidacionException, SQLException {
        if (poliza == null) {
            throw new ValidacionException("Seleccione una póliza válida para eliminar.");
        }
        if (aplicarReglaR1AvanceEstricto && poliza.getEstado().esUltimoEstado()) {
            throw new ValidacionException("Regla R1: Una póliza en estado Cerrada no puede eliminarse.");
        }

        int filas = polizaDAO.eliminar(poliza.getId());
        if (filas == 0) {
            throw new ValidacionException("La póliza ya no existe en la base de datos.");
        }
        recalcularDescuentosSiAplica();
    }

    public List<Seguro> listarPolizas() {
        List<Seguro> lista;
        try {
            lista = polizaDAO.listarTodas();
        } catch (SQLException e) {
            System.err.println("Error al listar pólizas: " + e.getMessage());
            return new java.util.ArrayList<>();
        }

        if (aplicarReglaR4DescuentoCantidad) {
            Map<Integer, Integer> conteoPorCliente = new HashMap<>();
            for (Seguro s : lista) {
                conteoPorCliente.merge(s.getCliente().getId(), 1, Integer::sum);
            }
            for (Seguro s : lista) {
                int cant = conteoPorCliente.getOrDefault(s.getCliente().getId(), 0);
                s.setFactorDescuento(cant >= 3 ? 0.90 : 1.0);
            }
        }
        return lista;
    }

    private void recalcularDescuentosSiAplica() {
        if (!aplicarReglaR4DescuentoCantidad) return;
        try {
            polizaDAO.actualizarPrimas(listarPolizas());
        } catch (SQLException e) {
            System.err.println("Error recalculando descuentos R4: " + e.getMessage());
        }
    }
}
