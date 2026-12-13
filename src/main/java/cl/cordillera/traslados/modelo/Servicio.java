package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.time.LocalDate;

/**
 * Elemento principal del negocio (C1): un servicio de traslado.
 * Es abstracta: no existe un "servicio" genérico, siempre es una mudanza,
 * un flete o un objeto especial.
 */
public abstract class Servicio {

    public static final int DISTANCIA_MIN = 1;
    public static final int DISTANCIA_MAX = 800;
    /** $900 por kilómetro, común a todos los tipos (C2). */
    public static final double VALOR_KM = 900;
    /** Regla R4: 10 % de descuento. */
    public static final double DESCUENTO = 0.10;

    private final String codigo;
    private Cliente cliente;
    private LocalDate fecha;
    private String comunaOrigen;
    private String comunaDestino;
    private int distanciaKm;
    private EstadoServicio estado;

    protected Servicio(String codigo, Cliente cliente, LocalDate fecha, String comunaOrigen,
                       String comunaDestino, int distanciaKm, EstadoServicio estado) throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setCliente(cliente);
        setFecha(fecha);
        setComunaOrigen(comunaOrigen);
        setComunaDestino(comunaDestino);
        setDistanciaKm(distanciaKm);
        setEstado(estado);
    }

    /**
     * C5: "TC-" + dos letras del tipo (MU, FL u OE) + cuatro dígitos.
     * Ej: TC-MU0019, TC-OE0004. No tiene setter: no se puede modificar.
     */
    private String validarCodigo(String codigo) throws ValidacionException {
        String valor = Validador.texto(codigo, "Código").toUpperCase();
        String prefijo = "TC-" + getTipo().getPrefijo();
        if (!valor.matches(prefijo + "\\d{4}")) {
            throw new ValidacionException("El código de " + getTipo().getNombre()
                    + " debe tener el formato " + prefijo + "0000 (ej: " + prefijo + "0019).");
        }
        return valor;
    }

    /** Cada tipo calcula su propio costo, sin el valor por kilómetro (polimorfismo, C2). */
    protected abstract double calcularCostoTipo();

    /** Cada subclase indica a qué tipo pertenece. */
    public abstract TipoServicio getTipo();

    /** Texto con los datos propios del tipo, para mostrarlo en la tabla. */
    public abstract String getDetalle();

    /** Costo sin descuento: lo propio del tipo + $900 por km. */
    public double calcularCostoBase() {
        return calcularCostoTipo() + VALOR_KM * distanciaKm;
    }

    /**
     * Costo final del servicio. Aplica la regla R4: si el cliente tiene 3 o más
     * servicios, se descuenta un 10 %. Como se calcula cada vez que se pide,
     * el descuento se actualiza solo cuando cambia la cantidad de servicios.
     */
    public final double calcularCosto() {
        double base = calcularCostoBase();
        if (cliente.tieneDescuento()) {
            return base * (1 - DESCUENTO);
        }
        return base;
    }

    public boolean tieneDescuento() {
        return cliente.tieneDescuento();
    }

    /** Búsqueda (RF3): por código o por RUT/nombre del cliente. */
    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(t)
                || cliente.getRut().toLowerCase().contains(t)
                || cliente.getNombre().toLowerCase().contains(t);
    }

    /** Sobrecarga (I3): combina la búsqueda por texto con el filtro por tipo. null = Todos. */
    public boolean coincideCon(String texto, TipoServicio tipo) {
        boolean tipoOk = (tipo == null) || getTipo() == tipo;
        return tipoOk && coincideCon(texto);
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) throws ValidacionException {
        if (fecha == null) {
            throw new ValidacionException("Debe seleccionar la fecha del servicio.");
        }
        this.fecha = fecha;
    }

    public String getComunaOrigen() {
        return comunaOrigen;
    }

    public void setComunaOrigen(String comunaOrigen) throws ValidacionException {
        this.comunaOrigen = Validador.texto(comunaOrigen, "Comuna de origen");
    }

    public String getComunaDestino() {
        return comunaDestino;
    }

    public void setComunaDestino(String comunaDestino) throws ValidacionException {
        this.comunaDestino = Validador.texto(comunaDestino, "Comuna de destino");
    }

    public int getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(int distanciaKm) throws ValidacionException {
        this.distanciaKm = Validador.rango(distanciaKm, DISTANCIA_MIN, DISTANCIA_MAX, "Distancia (km)");
    }

    public EstadoServicio getEstado() {
        return estado;
    }

    public void setEstado(EstadoServicio estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado.");
        }
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + cliente.getNombre();
    }
}
