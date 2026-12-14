package cl.duoc.motorsur.model;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Validaciones reutilizables del modelo. Todas lanzan IllegalArgumentException
 * con un mensaje que indica qué debe corregir el usuario.
 */
public final class Validador {

    private Validador() {
    }

    public static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + ": no puede estar vacío.");
        }
        return valor.trim();
    }

    public static int enteroEnRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    /** Valor mayor que minimoExclusivo y menor o igual que el maximo. */
    public static double decimalEnRango(double valor, double minimoExclusivo, double maximo, String campo) {
        if (valor <= minimoExclusivo || valor > maximo) {
            throw new IllegalArgumentException(campo + ": debe ser mayor que " + minimoExclusivo
                    + " y como máximo " + maximo + ".");
        }
        return valor;
    }

    /** Valida contra una lista cerrada (sin distinguir mayúsculas) y devuelve el valor oficial. */
    public static String opcion(String valor, List<String> permitidas, String campo) {
        if (valor != null) {
            for (String permitida : permitidas) {
                if (permitida.equalsIgnoreCase(valor.trim())) {
                    return permitida;
                }
            }
        }
        throw new IllegalArgumentException(campo + ": debe ser una de estas opciones: "
                + String.join(", ", permitidas) + ".");
    }

    /** Normaliza (mayúsculas, sin espacios) y valida la patente contra los formatos permitidos. */
    public static String patente(String valor, String ejemplos, Pattern... formatos) {
        String patente = textoObligatorio(valor, "Patente").toUpperCase().replace(" ", "");
        for (Pattern formato : formatos) {
            if (formato.matcher(patente).matches()) {
                return patente;
            }
        }
        throw new IllegalArgumentException("Patente: formato inválido. Ejemplos válidos: " + ejemplos + ".");
    }
}
