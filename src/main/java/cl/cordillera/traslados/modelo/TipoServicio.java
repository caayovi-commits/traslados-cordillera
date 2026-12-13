package cl.cordillera.traslados.modelo;

/**
 * Tipos de servicio. Cada tipo tiene las dos letras que van en su código (C5):
 * TC-MU0019, TC-FL0001, TC-OE0004.
 */
public enum TipoServicio {
    MUDANZA_RESIDENCIAL("Mudanza residencial", "MU"),
    FLETE("Flete", "FL"),
    OBJETO_ESPECIAL("Objeto especial", "OE");

    private final String nombre;
    private final String prefijo;

    TipoServicio(String nombre, String prefijo) {
        this.nombre = nombre;
        this.prefijo = prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrefijo() {
        return prefijo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
