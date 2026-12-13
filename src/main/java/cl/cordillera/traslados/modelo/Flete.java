package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.time.LocalDate;

/**
 * Transporte de carga. Datos propios: peso en kilos (1 a 1.500) y ayudantes (0 a 3).
 * No implementa Asegurable: la carga viaja bajo responsabilidad del cliente.
 */
public class Flete extends Servicio {

    public static final int PESO_MIN = 1;
    public static final int PESO_MAX = 1_500;
    public static final int AYUDANTES_MIN = 0;
    public static final int AYUDANTES_MAX = 3;

    private static final double TARIFA_BASE = 30_000;
    private static final double VALOR_KILO = 40;
    private static final double VALOR_AYUDANTE = 20_000;

    private int pesoKg;
    private int ayudantes;

    public Flete(String codigo, Cliente cliente, LocalDate fecha, String comunaOrigen,
                 String comunaDestino, int distanciaKm, EstadoServicio estado,
                 int pesoKg, int ayudantes) throws ValidacionException {
        super(codigo, cliente, fecha, comunaOrigen, comunaDestino, distanciaKm, estado);
        setPesoKg(pesoKg);
        setAyudantes(ayudantes);
    }

    /** $30.000 más $40 por kilo y $20.000 por ayudante. */
    @Override
    protected double calcularCostoTipo() {
        return TARIFA_BASE + VALOR_KILO * pesoKg + VALOR_AYUDANTE * ayudantes;
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.FLETE;
    }

    @Override
    public String getDetalle() {
        return pesoKg + " kg, " + ayudantes + " ayudante(s)";
    }

    public int getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(int pesoKg) throws ValidacionException {
        this.pesoKg = Validador.rango(pesoKg, PESO_MIN, PESO_MAX, "Peso (kg)");
    }

    public int getAyudantes() {
        return ayudantes;
    }

    public void setAyudantes(int ayudantes) throws ValidacionException {
        this.ayudantes = Validador.rango(ayudantes, AYUDANTES_MIN, AYUDANTES_MAX, "Ayudantes");
    }
}
