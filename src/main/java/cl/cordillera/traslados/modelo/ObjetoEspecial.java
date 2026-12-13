package cl.cordillera.traslados.modelo;

import cl.cordillera.traslados.excepciones.ValidacionException;

import java.time.LocalDate;
import java.util.List;

/**
 * Traslado de un objeto delicado. Datos propios: tipo de objeto
 * (piano, caja fuerte u obra de arte) y pisos por escalera (0 a 10).
 */
public class ObjetoEspecial extends Servicio implements Asegurable {

    public static final List<String> TIPOS_OBJETO = List.of("Piano", "Caja fuerte", "Obra de arte");
    public static final int PISOS_MIN = 0;
    public static final int PISOS_MAX = 10;

    private static final double VALOR_PISO = 15_000;

    private String tipoObjeto;
    private int pisosEscalera;

    public ObjetoEspecial(String codigo, Cliente cliente, LocalDate fecha, String comunaOrigen,
                          String comunaDestino, int distanciaKm, EstadoServicio estado,
                          String tipoObjeto, int pisosEscalera) throws ValidacionException {
        super(codigo, cliente, fecha, comunaOrigen, comunaDestino, distanciaKm, estado);
        setTipoObjeto(tipoObjeto);
        setPisosEscalera(pisosEscalera);
    }

    /** $120.000 piano, $90.000 caja fuerte o $150.000 obra de arte, más $15.000 por piso de escalera. */
    @Override
    protected double calcularCostoTipo() {
        double valorObjeto = switch (tipoObjeto) {
            case "Piano" -> 120_000;
            case "Caja fuerte" -> 90_000;
            default -> 150_000; // Obra de arte
        };
        return valorObjeto + VALOR_PISO * pisosEscalera;
    }

    /**
     * Regla definida para el caso: monto fijo cubierto según el objeto
     * (piano $3.000.000, caja fuerte $2.000.000, obra de arte $5.000.000).
     */
    @Override
    public double montoAsegurado() {
        return switch (tipoObjeto) {
            case "Piano" -> 3_000_000;
            case "Caja fuerte" -> 2_000_000;
            default -> 5_000_000;
        };
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.OBJETO_ESPECIAL;
    }

    @Override
    public String getDetalle() {
        return tipoObjeto + ", " + pisosEscalera + " piso(s) por escalera";
    }

    public String getTipoObjeto() {
        return tipoObjeto;
    }

    public void setTipoObjeto(String tipoObjeto) throws ValidacionException {
        this.tipoObjeto = Validador.opcion(tipoObjeto, TIPOS_OBJETO, "Tipo de objeto");
    }

    public int getPisosEscalera() {
        return pisosEscalera;
    }

    public void setPisosEscalera(int pisosEscalera) throws ValidacionException {
        this.pisosEscalera = Validador.rango(pisosEscalera, PISOS_MIN, PISOS_MAX, "Pisos por escalera");
    }
}
