package cl.cordillera.traslados.dao;

import cl.cordillera.traslados.excepciones.AccesoDatosException;
import cl.cordillera.traslados.excepciones.ValidacionException;
import cl.cordillera.traslados.modelo.Cliente;
import cl.cordillera.traslados.modelo.EstadoServicio;
import cl.cordillera.traslados.modelo.Flete;
import cl.cordillera.traslados.modelo.MudanzaResidencial;
import cl.cordillera.traslados.modelo.ObjetoEspecial;
import cl.cordillera.traslados.modelo.Servicio;
import cl.cordillera.traslados.modelo.TipoServicio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementación del ServicioDAO con MySQL.
 * Cada servicio se guarda en la tabla "servicio" (datos comunes) y en la tabla
 * de su tipo (datos propios). Todas las sentencias son parametrizadas (?).
 */
public class ServicioDAOMySQL implements ServicioDAO {

    private static final String SQL_LISTAR =
            "SELECT s.codigo, s.tipo, s.rut_cliente, s.fecha, s.comuna_origen, s.comuna_destino, "
            + "s.distancia_km, s.estado, m.ambientes, m.embalaje_incluido, f.peso_kg, f.ayudantes, "
            + "o.tipo_objeto, o.pisos_escalera "
            + "FROM servicio s "
            + "LEFT JOIN mudanza_residencial m ON m.codigo = s.codigo "
            + "LEFT JOIN flete f ON f.codigo = s.codigo "
            + "LEFT JOIN objeto_especial o ON o.codigo = s.codigo "
            + "ORDER BY s.codigo";

    private static final String SQL_INSERTAR_SERVICIO =
            "INSERT INTO servicio (codigo, tipo, rut_cliente, fecha, comuna_origen, comuna_destino, distancia_km, estado) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_MUDANZA =
            "INSERT INTO mudanza_residencial (codigo, ambientes, embalaje_incluido) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_FLETE =
            "INSERT INTO flete (codigo, peso_kg, ayudantes) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_OBJETO =
            "INSERT INTO objeto_especial (codigo, tipo_objeto, pisos_escalera) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_SERVICIO =
            "UPDATE servicio SET rut_cliente = ?, fecha = ?, comuna_origen = ?, comuna_destino = ?, "
            + "distancia_km = ?, estado = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_MUDANZA =
            "UPDATE mudanza_residencial SET ambientes = ?, embalaje_incluido = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_FLETE =
            "UPDATE flete SET peso_kg = ?, ayudantes = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_OBJETO =
            "UPDATE objeto_especial SET tipo_objeto = ?, pisos_escalera = ? WHERE codigo = ?";

    /** Las tablas de cada tipo tienen ON DELETE CASCADE, basta borrar el servicio. */
    private static final String SQL_ELIMINAR = "DELETE FROM servicio WHERE codigo = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM servicio WHERE codigo = ?";

    @Override
    public List<Servicio> listar(Map<String, Cliente> clientesPorRut) throws AccesoDatosException {
        List<Servicio> servicios = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Servicio servicio = mapear(rs, clientesPorRut);
                servicio.getCliente().agregarServicio(servicio);
                servicios.add(servicio);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron leer los servicios: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new AccesoDatosException("Hay un servicio con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return servicios;
    }

    /** Convierte una fila del ResultSet en el objeto del subtipo correcto. */
    private Servicio mapear(ResultSet rs, Map<String, Cliente> clientesPorRut)
            throws SQLException, ValidacionException {
        String codigo = rs.getString("codigo");
        TipoServicio tipo = TipoServicio.valueOf(rs.getString("tipo"));
        Cliente cliente = clientesPorRut.get(rs.getString("rut_cliente"));
        LocalDate fecha = rs.getDate("fecha").toLocalDate();
        String origen = rs.getString("comuna_origen");
        String destino = rs.getString("comuna_destino");
        int distancia = rs.getInt("distancia_km");
        EstadoServicio estado = EstadoServicio.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case MUDANZA_RESIDENCIAL -> new MudanzaResidencial(codigo, cliente, fecha, origen, destino, distancia,
                    estado, rs.getInt("ambientes"), rs.getBoolean("embalaje_incluido"));
            case FLETE -> new Flete(codigo, cliente, fecha, origen, destino, distancia,
                    estado, rs.getInt("peso_kg"), rs.getInt("ayudantes"));
            case OBJETO_ESPECIAL -> new ObjetoEspecial(codigo, cliente, fecha, origen, destino, distancia,
                    estado, rs.getString("tipo_objeto"), rs.getInt("pisos_escalera"));
        };
    }

    @Override
    public boolean insertar(Servicio servicio) throws AccesoDatosException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false); // transacción: se guardan las dos tablas o ninguna

            int filas;
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_SERVICIO)) {
                ps.setString(1, servicio.getCodigo());
                ps.setString(2, servicio.getTipo().name());
                ps.setString(3, servicio.getCliente().getRut());
                ps.setDate(4, Date.valueOf(servicio.getFecha()));
                ps.setString(5, servicio.getComunaOrigen());
                ps.setString(6, servicio.getComunaDestino());
                ps.setInt(7, servicio.getDistanciaKm());
                ps.setString(8, servicio.getEstado().name());
                filas = ps.executeUpdate();
            }
            filas += insertarDatosPropios(con, servicio);

            if (filas != 2) {
                con.rollback();
                return false;
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            deshacer(con);
            throw new AccesoDatosException("No se pudo registrar el servicio: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private int insertarDatosPropios(Connection con, Servicio servicio) throws SQLException {
        if (servicio instanceof MudanzaResidencial m) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MUDANZA)) {
                ps.setString(1, m.getCodigo());
                ps.setInt(2, m.getAmbientes());
                ps.setBoolean(3, m.isEmbalajeIncluido());
                return ps.executeUpdate();
            }
        } else if (servicio instanceof Flete f) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_FLETE)) {
                ps.setString(1, f.getCodigo());
                ps.setInt(2, f.getPesoKg());
                ps.setInt(3, f.getAyudantes());
                return ps.executeUpdate();
            }
        } else if (servicio instanceof ObjetoEspecial o) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_OBJETO)) {
                ps.setString(1, o.getCodigo());
                ps.setString(2, o.getTipoObjeto());
                ps.setInt(3, o.getPisosEscalera());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean actualizar(Servicio servicio) throws AccesoDatosException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            int filas;
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_SERVICIO)) {
                ps.setString(1, servicio.getCliente().getRut());
                ps.setDate(2, Date.valueOf(servicio.getFecha()));
                ps.setString(3, servicio.getComunaOrigen());
                ps.setString(4, servicio.getComunaDestino());
                ps.setInt(5, servicio.getDistanciaKm());
                ps.setString(6, servicio.getEstado().name());
                ps.setString(7, servicio.getCodigo());
                filas = ps.executeUpdate();
            }
            filas += actualizarDatosPropios(con, servicio);

            if (filas != 2) {
                con.rollback();
                return false;
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            deshacer(con);
            throw new AccesoDatosException("No se pudo actualizar el servicio: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private int actualizarDatosPropios(Connection con, Servicio servicio) throws SQLException {
        if (servicio instanceof MudanzaResidencial m) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_MUDANZA)) {
                ps.setInt(1, m.getAmbientes());
                ps.setBoolean(2, m.isEmbalajeIncluido());
                ps.setString(3, m.getCodigo());
                return ps.executeUpdate();
            }
        } else if (servicio instanceof Flete f) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_FLETE)) {
                ps.setInt(1, f.getPesoKg());
                ps.setInt(2, f.getAyudantes());
                ps.setString(3, f.getCodigo());
                return ps.executeUpdate();
            }
        } else if (servicio instanceof ObjetoEspecial o) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_OBJETO)) {
                ps.setString(1, o.getTipoObjeto());
                ps.setInt(2, o.getPisosEscalera());
                ps.setString(3, o.getCodigo());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean eliminar(String codigo) throws AccesoDatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existe(String codigo) throws AccesoDatosException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el código: " + e.getMessage(), e);
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}
