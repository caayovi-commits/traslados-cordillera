package cl.cordillera.traslados.repositorio;

import cl.cordillera.traslados.dao.ClienteDAO;
import cl.cordillera.traslados.dao.ServicioDAO;
import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.excepciones.ValidacionException;
import cl.cordillera.traslados.modelo.Cliente;
import cl.cordillera.traslados.modelo.Servicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Centraliza las operaciones sobre los servicios y clientes.
 * El controlador solo habla con esta clase; esta clase solo conoce las
 * interfaces DAO (no sabe si detrás hay MySQL, Oracle o un archivo).
 */
public class ServicioRepository {

    private final ServicioDAO servicioDAO;
    private final ClienteDAO clienteDAO;

    /** Clientes indexados por RUT: búsqueda directa y sin duplicados. */
    private final Map<String, Cliente> clientes = new LinkedHashMap<>();
    /** Servicios en el orden en que vienen de la base de datos. */
    private final List<Servicio> servicios = new ArrayList<>();

    /** Las implementaciones concretas se inyectan desde afuera (App). */
    public ServicioRepository(ServicioDAO servicioDAO, ClienteDAO clienteDAO) {
        this.servicioDAO = servicioDAO;
        this.clienteDAO = clienteDAO;
    }

    /** Vuelve a leer todo desde la base de datos para que memoria y BD coincidan. */
    public void cargar() throws AccesoDatosException {
        clientes.clear();
        servicios.clear();
        for (Cliente cliente : clienteDAO.listar()) {
            clientes.put(cliente.getRut(), cliente);
        }
        servicios.addAll(servicioDAO.listar(clientes));
    }

    public List<Servicio> getServicios() {
        return Collections.unmodifiableList(servicios);
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes.values());
    }

    public boolean existeCliente(String rut) {
        return clientes.containsKey(rut);
    }

    public boolean existeCodigo(String codigo) {
        return servicios.stream().anyMatch(s -> s.getCodigo().equalsIgnoreCase(codigo));
    }

    /**
     * Registra un servicio nuevo. Si su cliente no existe aún, lo registra primero (RF1).
     */
    public void registrar(Servicio servicio) throws ValidacionException, AccesoDatosException {
        if (existeCodigo(servicio.getCodigo()) || servicioDAO.existe(servicio.getCodigo())) {
            throw new ValidacionException("Ya existe un servicio con el código " + servicio.getCodigo()
                    + ". Ingrese un código distinto.");
        }
        registrarClienteSiEsNuevo(servicio.getCliente());
        if (!servicioDAO.insertar(servicio)) {
            throw new AccesoDatosException("No se pudo registrar el servicio " + servicio.getCodigo() + ".");
        }
        cargar();
    }

    private void registrarClienteSiEsNuevo(Cliente cliente) throws AccesoDatosException {
        if (!existeCliente(cliente.getRut()) && !clienteDAO.insertar(cliente)) {
            throw new AccesoDatosException("No se pudo registrar el cliente " + cliente.getRut() + ".");
        }
    }

    public void actualizar(Servicio servicio) throws AccesoDatosException {
        registrarClienteSiEsNuevo(servicio.getCliente());
        if (!servicioDAO.actualizar(servicio)) {
            throw new AccesoDatosException("No se encontró el servicio " + servicio.getCodigo() + " para actualizarlo.");
        }
        cargar();
    }

    public void eliminar(Servicio servicio) throws AccesoDatosException {
        if (!servicioDAO.eliminar(servicio.getCodigo())) {
            throw new AccesoDatosException("No se encontró el servicio " + servicio.getCodigo() + " para eliminarlo.");
        }
        cargar();
    }

    /** Total de servicios registrados. */
    public int contarServicios() {
        return servicios.size();
    }
}
