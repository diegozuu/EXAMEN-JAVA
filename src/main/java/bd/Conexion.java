package bd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestión de conexión JDBC a MySQL (RF8).
 * Credenciales configuradas: localhost:3306, usuario root, contraseña 3564.
 */
public class Conexion {
    private static final String HOST_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String URL = "jdbc:mysql://localhost:3306/mibase?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "3564";
    private static boolean esquemaInicializado = false;

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            if (!esquemaInicializado) {
                inicializarEsquema();
            }
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver JDBC de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }
        return connection;
    }

    private static synchronized void inicializarEsquema() {
        try (Connection rootConn = DriverManager.getConnection(HOST_URL, USER, PASSWORD);
             Statement st = rootConn.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS mibase CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
            st.executeUpdate("USE mibase");

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS cliente (" +
                "id INT NOT NULL AUTO_INCREMENT, " +
                "rut VARCHAR(12) NOT NULL, " +
                "nombre_completo VARCHAR(120) NOT NULL, " +
                "telefono CHAR(9) NOT NULL, " +
                "correo VARCHAR(160) NOT NULL, " +
                "PRIMARY KEY (id), " +
                "UNIQUE KEY uq_cliente_rut (rut)" +
                ") ENGINE=InnoDB"
            );

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS poliza_seguro (" +
                "id INT NOT NULL AUTO_INCREMENT, " +
                "codigo VARCHAR(10) NOT NULL, " +
                "cliente_id INT NOT NULL, " +
                "tipo ENUM('BASICO','NORMAL','PREMIUM') NOT NULL, " +
                "descripcion_general VARCHAR(300) NOT NULL, " +
                "descripcion_detallada TEXT NOT NULL, " +
                "porcentaje_cobertura DOUBLE NOT NULL, " +
                "estado ENUM('SOLICITUD','ACTIVA','CERRADA') NOT NULL DEFAULT 'SOLICITUD', " +
                "tope_consultas_anuales INT NULL, " +
                "copago_fijo_consulta DOUBLE NULL, " +
                "cantidad_especialidades INT NULL, " +
                "incluye_urgencia_dental TINYINT(1) NULL, " +
                "cobertura_internacional TINYINT(1) NULL, " +
                "monto_reembolso_anual_uf INT NULL, " +
                "prima_mensual DOUBLE NOT NULL, " +
                "PRIMARY KEY (id), " +
                "UNIQUE KEY uq_poliza_codigo (codigo), " +
                "KEY ix_poliza_cliente (cliente_id), " +
                "CONSTRAINT fk_poliza_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id) " +
                "ON UPDATE RESTRICT ON DELETE RESTRICT" +
                ") ENGINE=InnoDB"
            );

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM cliente")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate(
                        "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES " +
                        "('15.482.910-3', 'Camila Rojas Soto', '987654321', 'camila.rojas@ejemplo.cl')," +
                        "('18.234.567-8', 'Matías Fuentes Díaz', '912345678', 'matias.fuentes@ejemplo.cl')," +
                        "('12.987.654-K', 'Valentina Muñoz Pérez', '956781234', 'valentina.munoz@ejemplo.cl')"
                    );
                }
            }

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM poliza_seguro")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.executeUpdate(
                        "INSERT INTO poliza_seguro (codigo, cliente_id, tipo, descripcion_general, descripcion_detallada, " +
                        "porcentaje_cobertura, estado, tope_consultas_anuales, copago_fijo_consulta, " +
                        "cantidad_especialidades, incluye_urgencia_dental, cobertura_internacional, monto_reembolso_anual_uf, prima_mensual) VALUES " +
                        "('POL-100101', 1, 'BASICO', 'Plan de protección médica esencial para atenciones ambulatorias primarias.', " +
                        "'Cubre medicina general, exámenes de laboratorio básicos y urgencias ambulatorias simples.', 50, 'SOLICITUD', 6, 5000, NULL, NULL, NULL, NULL, 24200)," +
                        "('POL-100102', 2, 'NORMAL', 'Plan de cobertura equilibrada con acceso a especialistas y exámenes avanzados.', " +
                        "'Incluye consultas médicas especializadas, imagenología, tratamientos ambulatorios y urgencia dental.', 75, 'ACTIVA', NULL, NULL, 5, 1, NULL, NULL, 51000)," +
                        "('POL-100103', 3, 'PREMIUM', 'Plan de alta cobertura con hospitalización integral y respaldo internacional.', " +
                        "'Cobertura total en cirugías, hospitalización, medicamentos de alto costo y asistencia médica en el extranjero.', 100, 'ACTIVA', NULL, NULL, NULL, NULL, 1, 400, 88000)"
                    );
                }
            }

            esquemaInicializado = true;
            System.out.println("Conexión y esquema 'mibase' verificados correctamente.");
        } catch (SQLException e) {
            System.err.println("Error al inicializar esquema 'mibase': " + e.getMessage());
        }
    }

    public static void close(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Prueba de conexión exitosa.");
            close(conn);
        }
    }
}
