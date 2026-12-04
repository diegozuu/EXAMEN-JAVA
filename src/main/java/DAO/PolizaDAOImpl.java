package DAO;

import modelo.Cliente;
import modelo.EstadoPoliza;
import modelo.Seguro;
import modelo.SeguroBasico;
import modelo.SeguroNormal;
import modelo.SeguroPremium;
import modelo.TipoSeguro;
import modelo.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC (MySQL) de {@link PolizaDAO}.
 */
public class PolizaDAOImpl extends BaseDAO implements PolizaDAO {

    private static final String SQL_INSERT =
            "INSERT INTO poliza_seguro (" +
            "codigo, cliente_id, tipo, descripcion_general, descripcion_detallada, " +
            "porcentaje_cobertura, estado, tope_consultas_anuales, copago_fijo_consulta, " +
            "cantidad_especialidades, incluye_urgencia_dental, cobertura_internacional, " +
            "monto_reembolso_anual_uf, prima_mensual) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE poliza_seguro SET " +
            "codigo = ?, cliente_id = ?, tipo = ?, descripcion_general = ?, descripcion_detallada = ?, " +
            "porcentaje_cobertura = ?, estado = ?, tope_consultas_anuales = ?, copago_fijo_consulta = ?, " +
            "cantidad_especialidades = ?, incluye_urgencia_dental = ?, cobertura_internacional = ?, " +
            "monto_reembolso_anual_uf = ?, prima_mensual = ? " +
            "WHERE id = ?";

    private static final String SQL_LISTAR =
            "SELECT p.*, c.rut, c.nombre_completo, c.telefono, c.correo " +
            "FROM poliza_seguro p " +
            "INNER JOIN cliente c ON p.cliente_id = c.id " +
            "ORDER BY p.id DESC";

    @Override
    public void insertar(Seguro poliza) throws SQLException {
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            asignarCampos(ps, poliza);
            ps.executeUpdate();
        }
    }

    @Override
    public int actualizar(Seguro poliza) throws SQLException {
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            asignarCampos(ps, poliza);
            ps.setInt(15, poliza.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int eliminar(int id) throws SQLException {
        String sql = "DELETE FROM poliza_seguro WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    @Override
    public List<Seguro> listarTodas() throws SQLException {
        List<Seguro> lista = new ArrayList<>();
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    Seguro poliza = mapear(rs);
                    if (poliza != null) {
                        lista.add(poliza);
                    }
                } catch (ValidacionException e) {
                    // Fila inconsistente en BD: se omite y se informa, sin perder el resto de la lista.
                    System.err.println("Póliza omitida (id=" + rs.getInt("id") + "): " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM poliza_seguro WHERE codigo = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean existeCodigoEnOtroRegistro(String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM poliza_seguro WHERE codigo = ? AND id <> ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public String obtenerUltimoCodigo() throws SQLException {
        String sql = "SELECT codigo FROM poliza_seguro ORDER BY id DESC LIMIT 1";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString("codigo") : null;
        }
    }

    @Override
    public int contarPorCliente(int clienteId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM poliza_seguro WHERE cliente_id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarNoCerradasPorTipo(TipoSeguro tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM poliza_seguro WHERE tipo = ? AND estado <> 'CERRADA'";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public void actualizarPrimas(List<Seguro> polizas) throws SQLException {
        String sql = "UPDATE poliza_seguro SET prima_mensual = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Seguro s : polizas) {
                ps.setDouble(1, s.calcularPrimaMensual());
                ps.setInt(2, s.getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Asigna los parámetros 1 a 14, comunes a INSERT y UPDATE.
     * Los campos específicos de cada subtipo van en NULL cuando no aplican.
     */
    private void asignarCampos(PreparedStatement ps, Seguro poliza) throws SQLException {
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
    }

    /** Convierte la fila actual (póliza + cliente) en el subtipo de {@link Seguro} correspondiente. */
    private Seguro mapear(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(
                rs.getInt("cliente_id"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo"));

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        TipoSeguro tipo = TipoSeguro.desdeTexto(rs.getString("tipo"));
        String descGen = rs.getString("descripcion_general");
        String descDet = rs.getString("descripcion_detallada");
        double cobertura = rs.getDouble("porcentaje_cobertura");
        EstadoPoliza estado = EstadoPoliza.desdeTexto(rs.getString("estado"));

        if (tipo == TipoSeguro.BASICO) {
            int tope = rs.getInt("tope_consultas_anuales");
            double copago = rs.getDouble("copago_fijo_consulta");
            return new SeguroBasico(id, codigo, cliente, descGen, descDet, cobertura, estado,
                    tope > 0 ? tope : 6, copago >= 2000 ? copago : 5000);
        } else if (tipo == TipoSeguro.NORMAL) {
            int esp = rs.getInt("cantidad_especialidades");
            boolean dental = rs.getBoolean("incluye_urgencia_dental");
            return new SeguroNormal(id, codigo, cliente, descGen, descDet, cobertura, estado,
                    esp > 0 ? esp : 4, dental);
        } else if (tipo == TipoSeguro.PREMIUM) {
            boolean intl = rs.getBoolean("cobertura_internacional");
            int uf = rs.getInt("monto_reembolso_anual_uf");
            return new SeguroPremium(id, codigo, cliente, descGen, descDet, cobertura, estado,
                    intl, uf >= 50 ? uf : 300);
        }
        return null;
    }
}
