package cl.duoc.motorsur.exception;

/**
 * Error de acceso a la base de datos. Su mensaje se muestra al usuario.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
