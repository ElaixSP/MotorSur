package cl.duoc.motorsur.model;

import java.util.regex.Pattern;

/**
 * Camión. Costo de mantención: $80.000 más $15.000 por cada eje.
 */
public class Camion extends Vehiculo implements Inspeccionable {

    public static final String TIPO = "Camión";

    private static final Pattern[] FORMATOS = {
            Pattern.compile("[A-Z]{4}\\d{2}"), Pattern.compile("[A-Z]{2}\\d{4}")};
    private static final double COSTO_BASE = 80000;
    private static final double COSTO_POR_EJE = 15000;

    private double capacidadCarga;
    private int ejes;

    public Camion(String patente, String marca, String modelo, int anio, int kilometraje,
                  Propietario propietario, double capacidadCarga, int ejes) {
        super(Validador.patente(patente, "BCDF12 o AB1234", FORMATOS),
                marca, modelo, anio, kilometraje, propietario);
        setCapacidadCarga(capacidadCarga);
        setEjes(ejes);
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        this.capacidadCarga = Validador.decimalEnRango(capacidadCarga, 0, 45, "Capacidad de carga (toneladas)");
    }

    public int getEjes() {
        return ejes;
    }

    public void setEjes(int ejes) {
        this.ejes = Validador.enteroEnRango(ejes, 2, 9, "Cantidad de ejes");
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        return COSTO_BASE + COSTO_POR_EJE * ejes;
    }

    @Override
    public String getDetalleInspeccion() {
        return "Inspección de " + ejes + " ejes y carga de " + capacidadCarga + " toneladas.";
    }
}
