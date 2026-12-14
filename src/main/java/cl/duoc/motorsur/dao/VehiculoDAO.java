package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.model.Vehiculo;

import java.util.List;

/**
 * Contrato de acceso a datos de los vehículos. La implementación concreta
 * (con base de datos) es independiente de la lógica de negocio.
 */
public interface VehiculoDAO {

    /** @return todos los vehículos, cada uno como Auto, Motocicleta o Camión, con su propietario. */
    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    /** Guarda un vehículo nuevo; la base de datos genera el id y se asigna al objeto. */
    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    /** Modifica el vehículo con el mismo id (la patente no se modifica). */
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
