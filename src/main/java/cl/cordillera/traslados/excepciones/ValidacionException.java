package cl.cordillera.traslados.excepciones;

/**
 * Se lanza cuando un dato ingresado no cumple una regla del negocio
 * (campo vacio, fuera de rango, formato incorrecto, etc.).
 * El mensaje siempre indica que debe corregir el usuario.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
