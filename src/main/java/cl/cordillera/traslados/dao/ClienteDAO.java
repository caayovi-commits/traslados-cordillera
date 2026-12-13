package cl.cordillera.traslados.dao;

import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.modelo.Cliente;

import java.util.List;

/**
 * Contrato de acceso a datos de los clientes.
 */
public interface ClienteDAO {

    List<Cliente> listar() throws AccesoDatosException;

    boolean insertar(Cliente cliente) throws AccesoDatosException;
}
