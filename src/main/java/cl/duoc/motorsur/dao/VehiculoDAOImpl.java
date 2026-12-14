package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.conexion.ConexionBD;
import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.EstadoVehiculo;
import cl.duoc.motorsur.model.Motocicleta;
import cl.duoc.motorsur.model.Propietario;
import cl.duoc.motorsur.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Implementación del DAO de vehículos sobre Oracle (sentencias parametrizadas). */
public class VehiculoDAOImpl implements VehiculoDAO {

    private static final int TIPO_AUTO = 1;
    private static final int TIPO_MOTOCICLETA = 2;
    private static final int TIPO_CAMION = 3;

    private static final String SQL_SELECT =
            "SELECT v.id, v.patente, v.id_tipo, v.marca, v.modelo, v.anio, v.kilometraje, v.id_estado, "
            + "v.puertas, v.combustible, v.cilindrada, v.uso_moto, v.capacidad_carga, v.ejes, "
            + "p.id AS id_propietario, p.rut, p.nombre, p.telefono "
            + "FROM vehiculo v JOIN propietario p ON p.id = v.id_propietario ORDER BY v.id";

    private static final String SQL_INSERT =
            "INSERT INTO vehiculo (patente, id_tipo, id_propietario, id_estado, marca, modelo, anio, kilometraje, "
            + "puertas, combustible, cilindrada, uso_moto, capacidad_carga, ejes) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE vehiculo SET id_estado = ?, marca = ?, modelo = ?, anio = ?, kilometraje = ?, "
            + "puertas = ?, combustible = ?, cilindrada = ?, uso_moto = ?, capacidad_carga = ?, ejes = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM vehiculo WHERE id = ?";

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vehiculos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los vehículos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron obtener los vehículos: dato inválido en la base de datos ("
                    + e.getMessage() + ")", e);
        }
        return vehiculos;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, new String[]{"ID"})) {
            ps.setString(1, vehiculo.getPatente());
            ps.setInt(2, idTipo(vehiculo));
            ps.setInt(3, vehiculo.getPropietario().getId());
            ps.setInt(4, vehiculo.getEstado().getId());
            ps.setString(5, vehiculo.getMarca());
            ps.setString(6, vehiculo.getModelo());
            ps.setInt(7, vehiculo.getAnio());
            ps.setInt(8, vehiculo.getKilometraje());
            cargarDatosPropios(ps, vehiculo, 9);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el vehículo: no se afectó ninguna fila.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    vehiculo.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setInt(1, vehiculo.getEstado().getId());
            ps.setString(2, vehiculo.getMarca());
            ps.setString(3, vehiculo.getModelo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setInt(5, vehiculo.getKilometraje());
            cargarDatosPropios(ps, vehiculo, 6);
            ps.setInt(12, vehiculo.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar el vehículo: no existe el registro "
                        + vehiculo.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar el vehículo: no existe el registro " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el vehículo: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Propietario propietario = new Propietario(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        propietario.setId(rs.getInt("id_propietario"));

        String patente = rs.getString("patente");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        int kilometraje = rs.getInt("kilometraje");

        Vehiculo vehiculo;
        int tipo = rs.getInt("id_tipo");
        if (tipo == TIPO_AUTO) {
            vehiculo = new Auto(patente, marca, modelo, anio, kilometraje, propietario,
                    rs.getInt("puertas"), rs.getString("combustible"));
        } else if (tipo == TIPO_MOTOCICLETA) {
            vehiculo = new Motocicleta(patente, marca, modelo, anio, kilometraje, propietario,
                    rs.getInt("cilindrada"), rs.getString("uso_moto"));
        } else if (tipo == TIPO_CAMION) {
            vehiculo = new Camion(patente, marca, modelo, anio, kilometraje, propietario,
                    rs.getDouble("capacidad_carga"), rs.getInt("ejes"));
        } else {
            throw new SQLException("Tipo de vehículo desconocido (" + tipo + ").");
        }
        vehiculo.setId(rs.getInt("id"));
        vehiculo.setEstado(EstadoVehiculo.desdeId(rs.getInt("id_estado")));
        return vehiculo;
    }

    private int idTipo(Vehiculo vehiculo) {
        if (vehiculo instanceof Auto) {
            return TIPO_AUTO;
        }
        return vehiculo instanceof Motocicleta ? TIPO_MOTOCICLETA : TIPO_CAMION;
    }

    /**
     * Asigna 6 parámetros desde {@code inicio}: puertas, combustible, cilindrada, uso, capacidad, ejes.
     * Los datos que no son del tipo del vehículo se guardan como NULL.
     */
    private void cargarDatosPropios(PreparedStatement ps, Vehiculo v, int inicio) throws SQLException {
        int i = inicio;
        if (v instanceof Auto a) {
            ps.setInt(i, a.getPuertas());
            ps.setString(i + 1, a.getCombustible());
            ps.setNull(i + 2, Types.INTEGER);
            ps.setNull(i + 3, Types.VARCHAR);
            ps.setNull(i + 4, Types.NUMERIC);
            ps.setNull(i + 5, Types.INTEGER);
        } else if (v instanceof Motocicleta m) {
            ps.setNull(i, Types.INTEGER);
            ps.setNull(i + 1, Types.VARCHAR);
            ps.setInt(i + 2, m.getCilindrada());
            ps.setString(i + 3, m.getUso());
            ps.setNull(i + 4, Types.NUMERIC);
            ps.setNull(i + 5, Types.INTEGER);
        } else if (v instanceof Camion c) {
            ps.setNull(i, Types.INTEGER);
            ps.setNull(i + 1, Types.VARCHAR);
            ps.setNull(i + 2, Types.INTEGER);
            ps.setNull(i + 3, Types.VARCHAR);
            ps.setDouble(i + 4, c.getCapacidadCarga());
            ps.setInt(i + 5, c.getEjes());
        }
    }
}
