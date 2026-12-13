package cl.cordillera.traslados.modelo;

/**
 * Estados de un servicio en su orden definido (C6).
 * Todo servicio nuevo se registra en el primero: AGENDADO.
 */
public enum EstadoServicio {
    AGENDADO("Agendado"),
    EN_RUTA("En ruta"),
    ENTREGADO("Entregado"),
    CERRADO("Cerrado");

    private final String nombre;

    EstadoServicio(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Estado con el que se registra todo servicio nuevo. */
    public static EstadoServicio inicial() {
        return values()[0];
    }

    @Override
    public String toString() {
        return nombre;
    }
}
