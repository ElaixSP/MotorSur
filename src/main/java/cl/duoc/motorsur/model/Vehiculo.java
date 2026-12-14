package cl.duoc.motorsur.model;

import java.time.Year;

/**
 -La patente es el identificador único: se valida al crear el objeto y no tiene
 -método set, por lo que no puede modificarse una vez registrada.
 -El id vale 0 mientras el vehículo no ha sido almacenado.
 */
public abstract class Vehiculo {

    public static final int ANIO_MINIMO = 1980;

    private int id;
    private final String patente;
    private String marca;
    private String modelo;
    private int anio;
    private int kilometraje;
    private Propietario propietario;
    private EstadoVehiculo estado = EstadoVehiculo.RECIBIDO;
    private double porcentajeDescuento;

    /** @param patenteValidada patente ya normalizada y validada por la clase hija. */
    protected Vehiculo(String patenteValidada, String marca, String modelo, int anio,
                       int kilometraje, Propietario propietario) {
        this.patente = patenteValidada;
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setKilometraje(kilometraje);
        setPropietario(propietario);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.textoObligatorio(marca, "Marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = Validador.textoObligatorio(modelo, "Modelo");
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = Validador.enteroEnRango(anio, ANIO_MINIMO, Year.now().getValue(), "Año de fabricación");
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        if (kilometraje < 0) {
            throw new IllegalArgumentException("Kilometraje: no puede ser negativo.");
        }
        this.kilometraje = kilometraje;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("Propietario: debe seleccionar o registrar un propietario.");
        }
        this.propietario = propietario;
    }

    public EstadoVehiculo getEstado() {
        return estado;
    }

    public void setEstado(EstadoVehiculo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Estado: no puede estar vacío.");
        }
        this.estado = estado;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    /** @return tipo del vehículo: "Auto", "Motocicleta" o "Camión". */
    public abstract String getTipo();

    /** Costo estimado de mantención según la regla de cada tipo (polimorfismo). */
    public abstract double calcularCosto();

    /** Sobrecarga: costo estimado con un porcentaje de descuento aplicado. */
    public double calcularCosto(double porcentajeDescuento) {
        return calcularCosto() * (1 - porcentajeDescuento / 100);
    }

    /** @return costo con el descuento vigente del vehículo (0 si no tiene). */
    public double getCostoFinal() {
        return calcularCosto(porcentajeDescuento);
    }

    @Override
    public String toString() {
        return patente + " (" + getTipo() + ")";
    }
}
