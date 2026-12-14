package cl.duoc.motorsur.repository;

import cl.duoc.motorsur.config.Variantes;
import cl.duoc.motorsur.dao.PropietarioDAO;
import cl.duoc.motorsur.dao.VehiculoDAO;
import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.exception.ReglaNegocioException;
import cl.duoc.motorsur.model.EstadoVehiculo;
import cl.duoc.motorsur.model.Propietario;
import cl.duoc.motorsur.model.Vehiculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;


public class MotorSurRepository {

    private final VehiculoDAO vehiculoDAO;
    private final PropietarioDAO propietarioDAO;
    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final List<Propietario> propietarios = new ArrayList<>();

    public MotorSurRepository(VehiculoDAO vehiculoDAO, PropietarioDAO propietarioDAO) {
        this.vehiculoDAO = vehiculoDAO;
        this.propietarioDAO = propietarioDAO;
    }

    // ------------------------------------------------------------- consultas

    /** R4 */
    public void cargar() throws PersistenciaException {
        List<Vehiculo> leidos = vehiculoDAO.obtenerTodos();
        List<Propietario> leidosProp = propietarioDAO.obtenerTodos();
        vehiculos.clear();
        vehiculos.addAll(leidos);
        propietarios.clear();
        propietarios.addAll(leidosProp);
        aplicarDescuentos();
    }

    public List<Vehiculo> listarVehiculos() {
        return Collections.unmodifiableList(vehiculos);
    }

    public List<Propietario> listarPropietarios() {
        return Collections.unmodifiableList(propietarios);
    }

    public int cantidadVehiculos() {
        return vehiculos.size();
    }

    public double sumaCostos() {
        double suma = 0;
        for (Vehiculo v : vehiculos) {
            suma += v.getCostoFinal();
        }
        return suma;
    }

    public int contarVehiculos(Propietario propietario) {
        int cantidad = 0;
        for (Vehiculo v : vehiculos) {
            if (v.getPropietario().getId() == propietario.getId()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public boolean existePatente(String patente) {
        for (Vehiculo v : vehiculos) {
            if (v.getPatente().equalsIgnoreCase(patente.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean existeRut(String rut) {
        for (Propietario p : propietarios) {
            if (p.getRut().equalsIgnoreCase(rut.trim())) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------ escritura

    /**
     * Registra un vehículo nuevo (siempre en el primer estado). Si su propietario aún no
     * está almacenado (es id 0), lo registra en ese momento.
     */
    public void registrar(Vehiculo vehiculo) throws PersistenciaException, ReglaNegocioException {
        if (existePatente(vehiculo.getPatente())) {
            throw new ReglaNegocioException("La patente " + vehiculo.getPatente() + " ya está registrada.");
        }
        Propietario propietario = vehiculo.getPropietario();
        boolean propietarioNuevo = propietario.getId() == 0;
        if (propietarioNuevo && existeRut(propietario.getRut())) {
            throw new ReglaNegocioException("El RUT " + propietario.getRut()
                    + " ya está registrado: selecciónelo en la lista de propietarios.");
        }
        if (Variantes.R2_LIMITE_POR_PROPIETARIO && !propietarioNuevo
                && contarVehiculos(propietario) >= Variantes.LIMITE_POR_PROPIETARIO) {
            throw new ReglaNegocioException("No se puede registrar: " + propietario.getNombre() + " ya tiene "
                    + Variantes.LIMITE_POR_PROPIETARIO + " vehículos (límite por propietario).");
        }
        if (Variantes.R3_CAPACIDAD_POR_TIPO) {
            int maximo = Variantes.capacidadMaxima(vehiculo.getTipo());
            if (contarActivosPorTipo(vehiculo.getTipo()) >= maximo) {
                throw new ReglaNegocioException("No se puede registrar: el taller ya tiene " + maximo
                        + " vehículos de tipo " + vehiculo.getTipo() + " sin entregar (capacidad máxima).");
            }
        }

        vehiculo.setEstado(EstadoVehiculo.RECIBIDO);
        if (propietarioNuevo) {
            propietarioDAO.insertar(propietario);
        }
        vehiculoDAO.insertar(vehiculo);
        cargar();
    }

    /** Guarda los cambios de un vehículo que ya se registro*/
    public void actualizar(Vehiculo cambios) throws PersistenciaException, ReglaNegocioException {
        Vehiculo original = buscarPorId(cambios.getId());
        if (original == null) {
            throw new ReglaNegocioException("El vehículo " + cambios.getPatente() + " ya no existe.");
        }
        if (Variantes.R1_AVANCE_ESTADO) {
            if (original.getEstado().esUltimo()) {
                throw new ReglaNegocioException("El vehículo " + original.getPatente() + " está en estado "
                        + original.getEstado() + " y ya no puede editarse.");
            }
            EstadoVehiculo permitido = original.getEstado().siguiente();
            if (cambios.getEstado() != original.getEstado() && cambios.getEstado() != permitido) {
                throw new ReglaNegocioException("El estado solo puede avanzar de " + original.getEstado()
                        + " a " + permitido + ".");
            }
        }
        vehiculoDAO.actualizar(cambios);
        cargar();
    }

    public void eliminar(Vehiculo vehiculo) throws PersistenciaException, ReglaNegocioException {
        if (Variantes.R1_AVANCE_ESTADO && vehiculo.getEstado().esUltimo()) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " está en estado "
                    + vehiculo.getEstado() + " y ya no puede eliminarse.");
        }
        vehiculoDAO.eliminar(vehiculo.getId());
        cargar();
    }

    // ------------------------------------------------------------

    private Vehiculo buscarPorId(int id) {
        Iterator<Vehiculo> it = vehiculos.iterator();
        while (it.hasNext()) {
            Vehiculo v = it.next();
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    private int contarActivosPorTipo(String tipo) {
        int cantidad = 0;
        for (Vehiculo v : vehiculos) {
            if (v.getTipo().equals(tipo) && v.getEstado() != EstadoVehiculo.ENTREGADO) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /** R4: con 3 o más vehículos del mismo propietario, cada uno baja 10 % (se recalcula en cada carga). */
    private void aplicarDescuentos() {
        for (Vehiculo v : vehiculos) {
            boolean aplica = Variantes.R4_DESCUENTO_POR_CANTIDAD
                    && contarVehiculos(v.getPropietario()) >= Variantes.CANTIDAD_PARA_DESCUENTO;
            v.setPorcentajeDescuento(aplica ? Variantes.PORCENTAJE_DESCUENTO : 0);
        }
    }
}
