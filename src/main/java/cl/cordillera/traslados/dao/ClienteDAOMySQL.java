package cl.cordillera.traslados.dao;

import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.excepciones.ValidacionException;
import cl.cordillera.traslados.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del ClienteDAO con MySQL usando sentencias parametrizadas.
 */
public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_LISTAR = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_INSERTAR = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() throws AccesoDatosException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer los clientes: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new AccesoDatosException("Hay un cliente con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public boolean insertar(Cliente cliente) throws AccesoDatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar el cliente: " + e.getMessage(), e);
        }
    }
}
