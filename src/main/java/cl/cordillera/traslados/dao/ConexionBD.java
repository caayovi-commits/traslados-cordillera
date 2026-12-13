package cl.cordillera.traslados.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase única que centraliza los parámetros de conexión a MySQL.
 * Si cambia el servidor, el usuario o la clave, solo se modifica aquí.
 */
public final class ConexionBD {

    private static final String HOST = "localhost";
    private static final int PUERTO = 3306;
    private static final String BASE_DATOS = "traslados_cordillera";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?serverTimezone=America/Santiago&useSSL=false&allowPublicKeyRetrieval=true";

    private ConexionBD() {
    }

    /**
     * Abre una conexión nueva. Quien la pide debe cerrarla, idealmente con
     * try-with-resources para que se libere aunque ocurra un error.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexión de forma segura (se usa cuando no hay try-with-resources). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
