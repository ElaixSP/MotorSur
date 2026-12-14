package cl.duoc.motorsur.exception;

/**
 * Se lanza cuando una operación incumple una regla del negocio
 * (patente repetida, límite por propietario, capacidad por tipo, avance de estado...).
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
