package cl.duoc.motorsur.model;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Auto. Costo de mantención: $45.000, más $12.000 si usa diésel o menos $10.000 si es eléctrico.
 */
public class Auto extends Vehiculo implements Inspeccionable {

    public static final String TIPO = "Auto";
    public static final String BENCINA = "Bencina";
    public static final String DIESEL = "Diesel";
    public static final String ELECTRICO = "Electrico";
    public static final List<String> COMBUSTIBLES = List.of(BENCINA, DIESEL, ELECTRICO);

    private static final Pattern[] FORMATOS = {
            Pattern.compile("[A-Z]{4}\\d{2}"), Pattern.compile("[A-Z]{2}\\d{4}")};
    private static final double COSTO_BASE = 45000;
    private static final double RECARGO_DIESEL = 12000;
    private static final double DESCUENTO_ELECTRICO = 10000;

    private int puertas;
    private String combustible;

    public Auto(String patente, String marca, String modelo, int anio, int kilometraje,
                Propietario propietario, int puertas, String combustible) {
        super(Validador.patente(patente, "BCDF12 o AB1234", FORMATOS),
                marca, modelo, anio, kilometraje, propietario);
        setPuertas(puertas);
        setCombustible(combustible);
    }

    public int getPuertas() {
        return puertas;
    }

    public void setPuertas(int puertas) {
        this.puertas = Validador.enteroEnRango(puertas, 2, 5, "Cantidad de puertas");
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = Validador.opcion(combustible, COMBUSTIBLES, "Combustible");
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if (DIESEL.equals(combustible)) {
            costo += RECARGO_DIESEL;
        } else if (ELECTRICO.equals(combustible)) {
            costo -= DESCUENTO_ELECTRICO;
        }
        return costo;
    }

    @Override
    public String getDetalleInspeccion() {
        return ELECTRICO.equals(combustible)
                ? "Inspección de batería y sistema eléctrico."
                : "Inspección de frenos y sistema de combustión (" + combustible + ").";
    }
}
