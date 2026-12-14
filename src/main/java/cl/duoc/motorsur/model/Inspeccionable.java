package cl.duoc.motorsur.model;

/**
 * Comportamiento común (contrato) de los vehículos que pasan por una inspección
 * adicional en el taller: Auto y Camión.
 */
public interface Inspeccionable {

    /** @return descripción de la inspección adicional que requiere el vehículo. */
    String getDetalleInspeccion();
}
