package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.time.LocalDate;

/**
 * Traslado de una vivienda. Datos propios: ambientes (1 a 6) y embalaje incluido (sí o no).
 */
public class MudanzaResidencial extends Servicio implements Asegurable {

    public static final int AMBIENTES_MIN = 1;
    public static final int AMBIENTES_MAX = 6;

    private static final double VALOR_AMBIENTE = 70_000;
    private static final double VALOR_EMBALAJE_AMBIENTE = 25_000;
    private static final double ASEGURADO_AMBIENTE = 500_000;
    private static final double ASEGURADO_AMBIENTE_EMBALADO = 800_000;

    private int ambientes;
    private boolean embalajeIncluido;

    public MudanzaResidencial(String codigo, Cliente cliente, LocalDate fecha, String comunaOrigen,
                              String comunaDestino, int distanciaKm, EstadoServicio estado,
                              int ambientes, boolean embalajeIncluido) throws ValidacionException {
        super(codigo, cliente, fecha, comunaOrigen, comunaDestino, distanciaKm, estado);
        setAmbientes(ambientes);
        setEmbalajeIncluido(embalajeIncluido);
    }

    /** $70.000 por ambiente, más $25.000 por ambiente si incluye embalaje. */
    @Override
    protected double calcularCostoTipo() {
        double costo = VALOR_AMBIENTE * ambientes;
        if (embalajeIncluido) {
            costo += VALOR_EMBALAJE_AMBIENTE * ambientes;
        }
        return costo;
    }

    /**
     * Regla definida para el caso: el seguro cubre $500.000 por ambiente,
     * o $800.000 por ambiente si la carga va embalada por la empresa (menos riesgo de daño).
     */
    @Override
    public double montoAsegurado() {
        return (embalajeIncluido ? ASEGURADO_AMBIENTE_EMBALADO : ASEGURADO_AMBIENTE) * ambientes;
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.MUDANZA_RESIDENCIAL;
    }

    @Override
    public String getDetalle() {
        return ambientes + " ambiente(s), " + (embalajeIncluido ? "con embalaje" : "sin embalaje");
    }

    public int getAmbientes() {
        return ambientes;
    }

    public void setAmbientes(int ambientes) throws ValidacionException {
        this.ambientes = Validador.rango(ambientes, AMBIENTES_MIN, AMBIENTES_MAX, "Ambientes");
    }

    public boolean isEmbalajeIncluido() {
        return embalajeIncluido;
    }

    public void setEmbalajeIncluido(boolean embalajeIncluido) {
        this.embalajeIncluido = embalajeIncluido;
    }
}
