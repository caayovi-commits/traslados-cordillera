package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.util.List;

/**
 * Reune las validaciones reutilizables del modelo (C7).
 * Cada metodo lanza ValidacionException con un mensaje que indica que corregir.
 */
public final class Validador {

    private Validador() {
    }

    /** Verifica que un texto obligatorio no quede vacio. */
    public static String texto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /** Verifica que un entero este dentro del rango [min, max]. */
    public static int rango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

            /** Verifica que el valor pertenezca a una lista cerrada de opciones. */
    public static String opcion(String valor, List<String> opciones, String campo) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException("Debe seleccionar un valor válido para " + campo + ": " + opciones + ".");
        }
        return valor;
    }

    /** Convierte el texto de un formulario a entero, informando si no es numero. */
    public static int entero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto(texto, campo).replace(".", ""));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un número entero (sin decimales).");
        }
    }

            /**
     * Valida un RUT chileno con formato 12345678-9 (sin puntos) y su digito verificador (modulo 11).
     */
    public static String rut(String rut) throws ValidacionException {
        String valor = texto(rut, "RUT").toUpperCase().replace(".", "");
        if (!valor.matches("\\d{7,8}-[\\dK]")) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        String[] partes = valor.split("-");
        if (!calcularDv(partes[0]).equals(partes[1])) {
            throw new ValidacionException("El dígito verificador del RUT no es correcto.");
        }
        return valor;
    }

    private static String calcularDv(String numero) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }

    /** Telefono chileno de 9 dígitos (ej: 912345678). */
    public static String telefono(String telefono) throws ValidacionException {
        String valor = texto(telefono, "Teléfono").replace(" ", "");
        if (!valor.matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos (ej: 912345678).");
        }
        return valor;
    }
}
