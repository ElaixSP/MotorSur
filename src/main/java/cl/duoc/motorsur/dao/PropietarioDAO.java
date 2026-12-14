package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.model.Propietario;

import java.util.List;

/** Contrato de acceso a datos de los propietarios. */
public interface PropietarioDAO {

    List<Propietario> obtenerTodos() throws PersistenciaException;

    /** Guarda un propietario nuevo; la base de datos genera el id y se asigna al objeto. */
    void insertar(Propietario propietario) throws PersistenciaException;
}
