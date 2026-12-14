package cl.duoc.motorsur.dao;

import cl.duoc.motorsur.conexion.ConexionBD;
import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación del DAO de propietarios sobre Oracle (sentencias parametrizadas). */
public class PropietarioDAOImpl implements PropietarioDAO {

    private static final String SQL_SELECT =
            "SELECT id, rut, nombre, telefono FROM propietario ORDER BY nombre";

    private static final String SQL_INSERT =
            "INSERT INTO propietario (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Propietario> obtenerTodos() throws PersistenciaException {
        List<Propietario> propietarios = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Propietario p = new Propietario(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                p.setId(rs.getInt("id"));
                propietarios.add(p);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los propietarios: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron obtener los propietarios: dato inválido en la base de datos ("
                    + e.getMessage() + ")", e);
        }
        return propietarios;
    }

    @Override
    public void insertar(Propietario propietario) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, new String[]{"ID"})) {
            ps.setString(1, propietario.getRut());
            ps.setString(2, propietario.getNombre());
            ps.setString(3, propietario.getTelefono());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el propietario: no se afectó ninguna fila.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    propietario.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el propietario: " + e.getMessage(), e);
        }
    }
}
