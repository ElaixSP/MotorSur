package cl.duoc.motorsur.model;

/**
 * Estado de un vehículo en el taller (lista cerrada, en orden definido).
 * Todo vehículo se registra en el primero: RECIBIDO.
 */
public enum EstadoVehiculo {

    RECIBIDO(1, "Recibido", "estado-recibido"),
    EN_REPARACION(2, "En reparación", "estado-reparacion"),
    LISTO(3, "Listo", "estado-listo"),
    ENTREGADO(4, "Entregado", "estado-entregado");

    private final int id;
    private final String etiqueta;
    private final String claseCss;

    EstadoVehiculo(int id, String etiqueta, String claseCss) {
        this.id = id;
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public int getId() {
        return id;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Clase de la hoja de estilos con la que se pinta la fila (requisito I2). */
    public String getClaseCss() {
        return claseCss;
    }

    /** @return el estado que sigue en el orden definido, o null si es el último. */
    public EstadoVehiculo siguiente() {
        EstadoVehiculo[] todos = values();
        return ordinal() + 1 < todos.length ? todos[ordinal() + 1] : null;
    }

    public boolean esUltimo() {
        return siguiente() == null;
    }

    public static EstadoVehiculo desdeId(int id) {
        for (EstadoVehiculo estado : values()) {
            if (estado.id == id) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + id + ".");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
