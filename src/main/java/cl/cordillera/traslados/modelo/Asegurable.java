package cl.cordillera.traslados.modelo;

/**
 * Comportamiento común (C3): los servicios cuya carga queda cubierta por el
 * seguro de carga. Lo implementan MudanzaResidencial y ObjetoEspecial.
 * El Flete no lo implementa: la carga viaja bajo responsabilidad del cliente.
 */
public interface Asegurable {

    /** Devuelve el monto (en pesos) que cubre el seguro de carga del servicio. */
    double montoAsegurado();
}
