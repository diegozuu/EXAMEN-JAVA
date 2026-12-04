package DAO;

import conexion.CONEXIONBD;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Base común de los DAO: centraliza la obtención de la conexión JDBC
 * para que ninguna implementación tenga que repetir la validación de null.
 */
abstract class BaseDAO {

    /**
     * Abre una conexión nueva. El llamador debe cerrarla (try-with-resources).
     *
     * @throws SQLException si no hay conexión con MySQL
     */
    protected Connection conectar() throws SQLException {
        Connection conn = CONEXIONBD.getConnection();
        if (conn == null) {
            throw new SQLException("No hay conexión con la base de datos MySQL.");
        }
        return conn;
    }
}
