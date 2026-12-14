package cl.duoc.motorsur.model;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Motocicleta. Costo de mantención: $28.000, más $7.000 si supera los 250 cc.
 */
public class Motocicleta extends Vehiculo {

    public static final String TIPO = "Motocicleta";
    public static final String URBANA = "Urbana";
    public static final String DEPORTIVA = "Deportiva";
    public static final String TODOTERRENO = "Todoterreno";
    public static final List<String> USOS = List.of(URBANA, DEPORTIVA, TODOTERRENO);

    private static final Pattern[] FORMATOS = {Pattern.compile("[A-Z]{3}\\d{2}")};
    private static final double COSTO_BASE = 28000;
    private static final double RECARGO_CILINDRADA = 7000;
    private static final int LIMITE_CILINDRADA = 250;

    private int cilindrada;
    private String uso;

    public Motocicleta(String patente, String marca, String modelo, int anio, int kilometraje,
                       Propietario propietario, int cilindrada, String uso) {
        super(Validador.patente(patente, "BCD12", FORMATOS),
                marca, modelo, anio, kilometraje, propietario);
        setCilindrada(cilindrada);
        setUso(uso);
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = Validador.enteroEnRango(cilindrada, 50, 2000, "Cilindrada (cc)");
    }

    public String getUso() {
        return uso;
    }

    public void setUso(String uso) {
        this.uso = Validador.opcion(uso, USOS, "Tipo de uso");
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if (cilindrada > LIMITE_CILINDRADA) {
            costo += RECARGO_CILINDRADA;
        }
        return costo;
    }
}
