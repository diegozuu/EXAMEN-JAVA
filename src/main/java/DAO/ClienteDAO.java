package DAO;

import modelo.Cliente;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para la tabla {@code cliente}.
 * No contiene validaciones de negocio: solo persistencia.
 */
public interface ClienteDAO {

    /** Busca un cliente por RUT (ya normalizado). Devuelve {@code null} si no existe. */
    Cliente buscarPorRut(String rut) throws SQLException;

    /** Inserta el cliente y le asigna el ID generado por la base de datos. */
    Cliente insertar(Cliente cliente) throws SQLException;

    /** Actualiza rut, nombre, teléfono y correo del cliente según su ID. */
    void actualizar(Cliente cliente) throws SQLException;

    /** Lista todos los clientes ordenados por nombre. */
    List<Cliente> listarTodos() throws SQLException;
}
