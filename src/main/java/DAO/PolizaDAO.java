package DAO;

import modelo.Seguro;
import modelo.TipoSeguro;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para la tabla {@code poliza_seguro}.
 * No contiene reglas de negocio (R1-R4): solo persistencia y consultas.
 */
public interface PolizaDAO {

    /** Inserta una póliza (la prima mensual se calcula desde el objeto). */
    void insertar(Seguro poliza) throws SQLException;

    /**
     * Actualiza la póliza según su ID.
     *
     * @return cantidad de filas afectadas (0 si el ID no existe)
     */
    int actualizar(Seguro poliza) throws SQLException;

    /**
     * Elimina la póliza con ese ID.
     *
     * @return cantidad de filas afectadas (0 si ya no existía)
     */
    int eliminar(int id) throws SQLException;

    /** Lista todas las pólizas con su cliente (JOIN), de la más nueva a la más antigua. */
    List<Seguro> listarTodas() throws SQLException;

    boolean existeCodigo(String codigo) throws SQLException;

    boolean existeCodigoEnOtroRegistro(String codigo, int idExcluir) throws SQLException;

    /** Código de la última póliza insertada, o {@code null} si no hay ninguna. */
    String obtenerUltimoCodigo() throws SQLException;

    int contarPorCliente(int clienteId) throws SQLException;

    /** Cuenta pólizas del tipo indicado cuyo estado no es CERRADA. */
    int contarNoCerradasPorTipo(TipoSeguro tipo) throws SQLException;

    /** Persiste en lote la prima mensual de cada póliza (usado por la regla R4). */
    void actualizarPrimas(List<Seguro> polizas) throws SQLException;
}
