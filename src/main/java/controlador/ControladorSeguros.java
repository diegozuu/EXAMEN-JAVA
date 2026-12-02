package controlador;

import bd.CONEXIONBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.*;

/**
 * Controlador principal que gestiona la persistencia MySQL (RF8),
 * validaciones de negocio (C5, C6, C7) y operaciones CRUD para Clientes y Pólizas.
 */
public class ControladorSeguros {

    public static final int MAX_POLIZAS_POR_CLIENTE = 5;   // R2
    public static final int MAX_ACTIVAS_POR_TIPO = 20;     // R3
    private boolean aplicarReglaR1AvanceEstricto = false;
    private boolean aplicarReglaR2LimiteCliente = false;
    private boolean aplicarReglaR3CapacidadTipo = false;
    private boolean aplicarReglaR4DescuentoCantidad = false;

    public void setAplicarReglaR1AvanceEstricto(boolean v) { this.aplicarReglaR1AvanceEstricto = v; }
    public void setAplicarReglaR2LimiteCliente(boolean v) { this.aplicarReglaR2LimiteCliente = v; }
    public void setAplicarReglaR3CapacidadTipo(boolean v) { this.aplicarReglaR3CapacidadTipo = v; }
    public void setAplicarReglaR4DescuentoCantidad(boolean v) { this.aplicarReglaR4DescuentoCantidad = v; }

    public boolean isAplicarReglaR1AvanceEstricto() { return aplicarReglaR1AvanceEstricto; }
    public boolean isAplicarReglaR2LimiteCliente() { return aplicarReglaR2LimiteCliente; }
    public boolean isAplicarReglaR3CapacidadTipo() { return aplicarReglaR3CapacidadTipo; }
    public boolean isAplicarReglaR4DescuentoCantidad() { return aplicarReglaR4DescuentoCantidad; }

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

        Cliente existente = buscarClientePorRut(rutNormalizado);
        if (existente != null) {
            return existente;
        }

        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("No hay conexión con la base de datos MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, rutNormalizado);
                ps.setString(2, nombre.trim());
                ps.setString(3, telefono.trim());
                ps.setString(4, correo.trim().toLowerCase());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return new Cliente(rs.getInt(1), rutNormalizado, nombre.trim(), telefono.trim(), correo.trim().toLowerCase());
                    }
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID del cliente registrado.");
    }

    public Cliente actualizarCliente(int clienteId, String rut, String nombre, String telefono, String correo) throws ValidacionException, SQLException {
        validarDatosCliente(rut, nombre, telefono, correo);
        String rutNormalizado = normalizarRut(rut);

        Cliente otroConMismoRut = buscarClientePorRut(rutNormalizado);
        if (otroConMismoRut != null && otroConMismoRut.getId() != clienteId) {
            throw new ValidacionException("Ya existe otro cliente registrado con el RUT " + rutNormalizado + ".");
        }

        String sql = "UPDATE cliente SET rut = ?, nombre_completo = ?, telefono = ?, correo = ? WHERE id = ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("No hay conexión con la base de datos MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rutNormalizado);
                ps.setString(2, nombre.trim());
                ps.setString(3, telefono.trim());
                ps.setString(4, correo.trim().toLowerCase());
                ps.setInt(5, clienteId);
                ps.executeUpdate();
            }
        }
        return new Cliente(clienteId, rutNormalizado, nombre.trim(), telefono.trim(), correo.trim().toLowerCase());
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) return null;
        String rutNorm = normalizarRut(rut);
        String sql = "SELECT id, rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) return null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rutNorm);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Cliente(
                            rs.getInt("id"),
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                        );
                    }
                }
            }
        }
        return null;
    }

    public List<Cliente> listarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo ASC";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) return lista;
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar clientes: " + e.getMessage());
        }
        return lista;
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

    public boolean existeCodigoPoliza(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM poliza_seguro WHERE codigo = ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("Sin conexión a MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim().toUpperCase());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public boolean existeCodigoPolizaEnOtroRegistro(String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM poliza_seguro WHERE codigo = ? AND id <> ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("Sin conexión a MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim().toUpperCase());
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public String sugerirSiguienteCodigo() {
        String sql = "SELECT codigo FROM poliza_seguro ORDER BY id DESC LIMIT 1";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String ultimo = rs.getString("codigo");
                        if (ultimo != null && ultimo.matches("^POL-[0-9]{6}$")) {
                            int num = Integer.parseInt(ultimo.substring(4)) + 1;
                            return String.format("POL-%06d", num);
                        }
                    }
                }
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
            int actuales = contarPolizasPorCliente(poliza.getCliente().getId());
            if (actuales >= MAX_POLIZAS_POR_CLIENTE) {
                throw new ValidacionException("Regla R2: El cliente ya alcanzó el máximo permitido de " + MAX_POLIZAS_POR_CLIENTE + " pólizas.");
            }
        }
        if (aplicarReglaR3CapacidadTipo) {
            int vigentesTipo = contarPolizasNoCerradasPorTipo(poliza.getTipoSeguro());
            if (vigentesTipo >= MAX_ACTIVAS_POR_TIPO) {
                throw new ValidacionException("Regla R3: Se alcanzó la capacidad máxima de " + MAX_ACTIVAS_POR_TIPO + " pólizas activas/en solicitud para " + poliza.getTipoSeguro().getEtiqueta() + ".");
            }
        }

        String sql = "INSERT INTO poliza_seguro (" +
                "codigo, cliente_id, tipo, descripcion_general, descripcion_detallada, " +
                "porcentaje_cobertura, estado, tope_consultas_anuales, copago_fijo_consulta, " +
                "cantidad_especialidades, incluye_urgencia_dental, cobertura_internacional, " +
                "monto_reembolso_anual_uf, prima_mensual) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("No se pudo conectar con MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, poliza.getCodigo());
                ps.setInt(2, poliza.getCliente().getId());
                ps.setString(3, poliza.getTipoSeguro().name());
                ps.setString(4, poliza.getDescripcionGeneral());
                ps.setString(5, poliza.getDescripcionDetallada());
                ps.setDouble(6, poliza.getPorcentajeCobertura());
                ps.setString(7, poliza.getEstado().name());

                if (poliza instanceof SeguroBasico) {
                    SeguroBasico sb = (SeguroBasico) poliza;
                    ps.setInt(8, sb.getTopeConsultasAnuales());
                    ps.setDouble(9, sb.getCopagoFijoConsulta());
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.TINYINT);
                    ps.setNull(12, Types.TINYINT);
                    ps.setNull(13, Types.INTEGER);
                } else if (poliza instanceof SeguroNormal) {
                    SeguroNormal sn = (SeguroNormal) poliza;
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.DOUBLE);
                    ps.setInt(10, sn.getCantidadEspecialidades());
                    ps.setBoolean(11, sn.isIncluyeUrgenciaDental());
                    ps.setNull(12, Types.TINYINT);
                    ps.setNull(13, Types.INTEGER);
                } else if (poliza instanceof SeguroPremium) {
                    SeguroPremium sp = (SeguroPremium) poliza;
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.DOUBLE);
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.TINYINT);
                    ps.setBoolean(12, sp.isCoberturaInternacional());
                    ps.setInt(13, sp.getMontoReembolsoAnualUF());
                }

                ps.setDouble(14, poliza.calcularPrimaMensual());
                ps.executeUpdate();
            }
        }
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

        String sql = "UPDATE poliza_seguro SET " +
                "codigo = ?, cliente_id = ?, tipo = ?, descripcion_general = ?, descripcion_detallada = ?, " +
                "porcentaje_cobertura = ?, estado = ?, tope_consultas_anuales = ?, copago_fijo_consulta = ?, " +
                "cantidad_especialidades = ?, incluye_urgencia_dental = ?, cobertura_internacional = ?, " +
                "monto_reembolso_anual_uf = ?, prima_mensual = ? " +
                "WHERE id = ?";

        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("No se pudo conectar con MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, polizaEditada.getCodigo());
                ps.setInt(2, polizaEditada.getCliente().getId());
                ps.setString(3, polizaEditada.getTipoSeguro().name());
                ps.setString(4, polizaEditada.getDescripcionGeneral());
                ps.setString(5, polizaEditada.getDescripcionDetallada());
                ps.setDouble(6, polizaEditada.getPorcentajeCobertura());
                ps.setString(7, polizaEditada.getEstado().name());

                if (polizaEditada instanceof SeguroBasico) {
                    SeguroBasico sb = (SeguroBasico) polizaEditada;
                    ps.setInt(8, sb.getTopeConsultasAnuales());
                    ps.setDouble(9, sb.getCopagoFijoConsulta());
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.TINYINT);
                    ps.setNull(12, Types.TINYINT);
                    ps.setNull(13, Types.INTEGER);
                } else if (polizaEditada instanceof SeguroNormal) {
                    SeguroNormal sn = (SeguroNormal) polizaEditada;
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.DOUBLE);
                    ps.setInt(10, sn.getCantidadEspecialidades());
                    ps.setBoolean(11, sn.isIncluyeUrgenciaDental());
                    ps.setNull(12, Types.TINYINT);
                    ps.setNull(13, Types.INTEGER);
                } else if (polizaEditada instanceof SeguroPremium) {
                    SeguroPremium sp = (SeguroPremium) polizaEditada;
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.DOUBLE);
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.TINYINT);
                    ps.setBoolean(12, sp.isCoberturaInternacional());
                    ps.setInt(13, sp.getMontoReembolsoAnualUF());
                }

                ps.setDouble(14, polizaEditada.calcularPrimaMensual());
                ps.setInt(15, polizaEditada.getId());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new ValidacionException("No se encontró la póliza con ID " + polizaEditada.getId() + ".");
                }
            }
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

        String sql = "DELETE FROM poliza_seguro WHERE id = ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) throw new SQLException("No se pudo conectar con MySQL.");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, poliza.getId());
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new ValidacionException("La póliza ya no existe en la base de datos.");
                }
            }
        }
        recalcularDescuentosSiAplica();
    }

    public List<Seguro> listarPolizas() {
        List<Seguro> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.rut, c.nombre_completo, c.telefono, c.correo " +
                     "FROM poliza_seguro p " +
                     "INNER JOIN cliente c ON p.cliente_id = c.id " +
                     "ORDER BY p.id DESC";

        Map<Integer, Integer> conteoPorCliente = new HashMap<>();

        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) return lista;
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cliente = new Cliente(
                        rs.getInt("cliente_id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                    );
                    conteoPorCliente.put(cliente.getId(), conteoPorCliente.getOrDefault(cliente.getId(), 0) + 1);

                    int id = rs.getInt("id");
                    String codigo = rs.getString("codigo");
                    TipoSeguro tipo = TipoSeguro.desdeTexto(rs.getString("tipo"));
                    String descGen = rs.getString("descripcion_general");
                    String descDet = rs.getString("descripcion_detallada");
                    double cobertura = rs.getDouble("porcentaje_cobertura");
                    EstadoPoliza estado = EstadoPoliza.desdeTexto(rs.getString("estado"));

                    Seguro poliza = null;
                    if (tipo == TipoSeguro.BASICO) {
                        int tope = rs.getInt("tope_consultas_anuales");
                        double copago = rs.getDouble("copago_fijo_consulta");
                        poliza = new SeguroBasico(id, codigo, cliente, descGen, descDet, cobertura, estado,
                                tope > 0 ? tope : 6, copago >= 2000 ? copago : 5000);
                    } else if (tipo == TipoSeguro.NORMAL) {
                        int esp = rs.getInt("cantidad_especialidades");
                        boolean dental = rs.getBoolean("incluye_urgencia_dental");
                        poliza = new SeguroNormal(id, codigo, cliente, descGen, descDet, cobertura, estado,
                                esp > 0 ? esp : 4, dental);
                    } else if (tipo == TipoSeguro.PREMIUM) {
                        boolean intl = rs.getBoolean("cobertura_internacional");
                        int uf = rs.getInt("monto_reembolso_anual_uf");
                        poliza = new SeguroPremium(id, codigo, cliente, descGen, descDet, cobertura, estado,
                                intl, uf >= 50 ? uf : 300);
                    }
                    if (poliza != null) {
                        lista.add(poliza);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al listar pólizas: " + e.getMessage());
        }

        if (aplicarReglaR4DescuentoCantidad) {
            for (Seguro s : lista) {
                int cant = conteoPorCliente.getOrDefault(s.getCliente().getId(), 0);
                s.setFactorDescuento(cant >= 3 ? 0.90 : 1.0);
            }
        }
        return lista;
    }

    private int contarPolizasPorCliente(int clienteId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM poliza_seguro WHERE cliente_id = ?";
        try (Connection conn = CONEXIONBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int contarPolizasNoCerradasPorTipo(TipoSeguro tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM poliza_seguro WHERE tipo = ? AND estado <> 'CERRADA'";
        try (Connection conn = CONEXIONBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void recalcularDescuentosSiAplica() {
        if (!aplicarReglaR4DescuentoCantidad) return;
        List<Seguro> todas = listarPolizas();
        String sql = "UPDATE poliza_seguro SET prima_mensual = ? WHERE id = ?";
        try (Connection conn = CONEXIONBD.getConnection()) {
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Seguro s : todas) {
                    ps.setDouble(1, s.calcularPrimaMensual());
                    ps.setInt(2, s.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            System.err.println("Error recalculando descuentos R4: " + e.getMessage());
        }
    }
}
