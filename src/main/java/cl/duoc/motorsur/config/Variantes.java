package cl.duoc.motorsur.config;

import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.Motocicleta;

/**
 * Variantes sorteadas por el docente (reglas de negocio R1 a R4).
 * <p>
 * Para la defensa: deje en {@code true} SOLO la regla que les tocó y en {@code false}
 * las demás. Los requisitos de interfaz (I1 a I4) están siempre activos.
 */
public final class Variantes {

/** R1: el estado solo avanza al siguiente; en el último estado no se edita ni elimina. */
    public static final boolean R1_AVANCE_ESTADO = true;

/** R2: máximo de vehículos por propietario. */
    public static final boolean R2_LIMITE_POR_PROPIETARIO = true;
    public static final int LIMITE_POR_PROPIETARIO = 3;

/** R3: capacidad máxima por tipo, sin contar los vehículos Entregados. */
    public static final boolean R3_CAPACIDAD_POR_TIPO = true;

/** R4: con 3 o más vehículos del mismo propietario, el costo de cada uno baja 10 %. */
    public static final boolean R4_DESCUENTO_POR_CANTIDAD = true;
    public static final int CANTIDAD_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 10;

    private Variantes() {
    }

    public static int capacidadMaxima(String tipo) {
        return switch (tipo) {
            case Camion.TIPO -> 3;
            case Motocicleta.TIPO -> 6;
            case Auto.TIPO -> 10;
            default -> throw new IllegalArgumentException("Tipo desconocido: " + tipo);
        };
    }
}
