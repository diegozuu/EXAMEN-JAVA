package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class CONEXIONBD {
    private static final String URL = "jdbc:mysql://localhost:3306/mibase";
    private static final String USUARIO = "root";
    private static final String CLAVE = "3564";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
            return null;
        }
    }
}
