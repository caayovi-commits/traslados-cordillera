package cl.cordillera.traslados.excepciones;

/**
 * Envuelve los errores de la base de datos (SQLException) para que
 * las capas superiores no dependan de JDBC.
 */
public class AccesoDatosException extends Exception {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public AccesoDatosException(String mensaje) {
        super(mensaje);
    }
}
