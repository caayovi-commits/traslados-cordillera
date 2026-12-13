package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entidad relacionada (C4). Un cliente puede tener varios servicios (1 a muchos).
 */
public class Cliente {

    /** Desde esta cantidad de servicios se aplica el descuento de la regla R4. */
    public static final int SERVICIOS_PARA_DESCUENTO = 3;

    private final String rut;
    private String nombre;
    private String telefono;
    private final List<Servicio> servicios;

    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        this.rut = Validador.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        this.servicios = new ArrayList<>();
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.texto(nombre, "Nombre del cliente");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.telefono(telefono);
    }

    /** Asocia un servicio a este cliente (lado "muchos" de la relación). */
    public void agregarServicio(Servicio servicio) {
        if (!servicios.contains(servicio)) {
            servicios.add(servicio);
        }
    }

    public void quitarServicio(Servicio servicio) {
        servicios.remove(servicio);
    }

    /** Lista de solo lectura: solo se modifica con agregar/quitar. */
    public List<Servicio> getServicios() {
        return Collections.unmodifiableList(servicios);
    }

    public int getCantidadServicios() {
        return servicios.size();
    }

    /** Regla R4: con 3 o más servicios, cada uno tiene 10 % de descuento. */
    public boolean tieneDescuento() {
        return servicios.size() >= SERVICIOS_PARA_DESCUENTO;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
