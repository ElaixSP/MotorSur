package cl.duoc.motorsur.model;

/**
 * Propietario de uno o varios vehículos (relación uno a muchos con Vehiculo).
 * El id vale 0 mientras no está almacenado en la base de datos.
 */
public class Propietario {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Propietario(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    /** Acepta 12.345.678-5 o 12345678-5; guarda sin puntos y valida el dígito verificador. */
    public void setRut(String rut) {
        String limpio = Validador.textoObligatorio(rut, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("RUT: formato inválido. Use el formato 12345678-5 (con guion y dígito verificador).");
        }
        String cuerpo = limpio.substring(0, limpio.indexOf('-'));
        char digito = limpio.charAt(limpio.length() - 1);
        if (digito != calcularDigitoVerificador(cuerpo)) {
            throw new IllegalArgumentException("RUT: el dígito verificador no corresponde al número ingresado.");
        }
        this.rut = limpio;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        return resultado == 10 ? 'K' : (char) ('0' + resultado);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.textoObligatorio(nombre, "Nombre completo");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        String limpio = Validador.textoObligatorio(telefono, "Teléfono");
        if (!limpio.matches("\\d{9}")) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos (solo números).");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
