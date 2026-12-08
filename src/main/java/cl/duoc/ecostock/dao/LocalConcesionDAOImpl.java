package cl.duoc.ecostock.dao;

import cl.duoc.ecostock.conexion.ConexionBD;
import cl.duoc.ecostock.model.LocalConcesion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de LocalConcesionDAO con MySQL.
 */
public class LocalConcesionDAOImpl implements LocalConcesionDAO {

    @Override
    public List<LocalConcesion> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id, rut, nombre, pabellon, correo FROM local_concesion ORDER BY nombre";
        List<LocalConcesion> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalConcesion local = new LocalConcesion(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getInt("pabellon"),
                        rs.getString("correo"));
                local.setId(rs.getInt("id"));
                lista.add(local);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de locales.", e);
        }
    }

    @Override
    public void insertar(LocalConcesion local) throws PersistenciaException {
        String sql = "INSERT INTO local_concesion (rut, nombre, pabellon, correo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, local.getRut());
            ps.setString(2, local.getNombre());
            ps.setInt(3, local.getPabellon());
            ps.setString(4, local.getCorreo());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No fue posible registrar el local.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    local.setId(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un local con el RUT " + local.getRut() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el local.", e);
        }
    }
}