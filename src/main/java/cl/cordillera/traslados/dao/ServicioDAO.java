package cl.cordillera.traslados.dao;

import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.modelo.Cliente;
import cl.cordillera.traslados.modelo.Servicio;

import java.util.List;
import java.util.Map;

/**
 * Contrato de acceso a datos de los servicios. El Repository solo conoce
 * esta interfaz, no la implementación concreta.
 */
public interface ServicioDAO {

    /**
     * Lee todos los servicios y los asocia a los clientes ya cargados
     * (mapa RUT -> Cliente), para que cada cliente sea un único objeto.
     */
    List<Servicio> listar(Map<String, Cliente> clientesPorRut) throws AccesoDatosException;

    boolean insertar(Servicio servicio) throws AccesoDatosException;

    boolean actualizar(Servicio servicio) throws AccesoDatosException;

    boolean eliminar(String codigo) throws AccesoDatosException;

    boolean existe(String codigo) throws AccesoDatosException;
}
