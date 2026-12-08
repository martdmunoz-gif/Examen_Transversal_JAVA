package cl.duoc.ecostock.dao;

import cl.duoc.ecostock.conexion.ConexionBD;
import cl.duoc.ecostock.model.AlimentoRescatado;
import cl.duoc.ecostock.model.LocalConcesion;
import cl.duoc.ecostock.model.PlatoPreparado;
import cl.duoc.ecostock.model.ProductoEnvasado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de AlimentoRescatadoDAO con MySQL.
 * Los dos tipos se guardan en la misma tabla (alimento_rescatado).
 */
public class AlimentoRescatadoDAOImpl implements AlimentoRescatadoDAO {

    private static final int TIPO_PLATO = 1;
    private static final int TIPO_ENVASADO = 2;

    @Override
    public List<AlimentoRescatado> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT a.id, a.id_tipo, a.codigo, a.nombre, a.precio_base, a.cantidad,
                       a.horas_restantes, a.estado, a.tipo_dieta, a.requiere_calentado,
                       a.categoria, a.dias_margen,
                       l.id AS id_local, l.rut, l.nombre AS nombre_local, l.pabellon, l.correo
                FROM alimento_rescatado a
                JOIN local_concesion l ON a.id_local = l.id
                ORDER BY a.id
                """;
        List<AlimentoRescatado> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalConcesion local = new LocalConcesion(
                        rs.getString("rut"),
                        rs.getString("nombre_local"),
                        rs.getInt("pabellon"),
                        rs.getString("correo"));
                local.setId(rs.getInt("id_local"));

                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                int precioBase = rs.getInt("precio_base");
                int cantidad = rs.getInt("cantidad");
                int horasRestantes = rs.getInt("horas_restantes");

                AlimentoRescatado alimento;
                if (rs.getInt("id_tipo") == TIPO_PLATO) {
                    alimento = new PlatoPreparado(codigo, nombre, precioBase, cantidad, horasRestantes, local,
                            rs.getString("tipo_dieta"),
                            rs.getBoolean("requiere_calentado"));
                } else {
                    alimento = new ProductoEnvasado(codigo, nombre, precioBase, cantidad, horasRestantes, local,
                            rs.getString("categoria"),
                            rs.getInt("dias_margen"));
                }
                alimento.setId(rs.getInt("id"));
                alimento.setEstado(rs.getString("estado"));
                lista.add(alimento);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de lotes.", e);
        }
    }

    @Override
    public void insertar(AlimentoRescatado alimento) throws PersistenciaException {
        String sql = """
                INSERT INTO alimento_rescatado (id_tipo, id_local, codigo, nombre, precio_base,
                    cantidad, horas_restantes, estado, tipo_dieta, requiere_calentado,
                    categoria, dias_margen)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, alimento);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No fue posible registrar el lote.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    alimento.setId(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un lote con el código " + alimento.getCodigo() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el lote.", e);
        }
    }

    @Override
    public void actualizar(AlimentoRescatado alimento) throws PersistenciaException {
        String sql = """
                UPDATE alimento_rescatado
                SET id_tipo = ?, id_local = ?, codigo = ?, nombre = ?, precio_base = ?,
                    cantidad = ?, horas_restantes = ?, estado = ?, tipo_dieta = ?,
                    requiere_calentado = ?, categoria = ?, dias_margen = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, alimento);
            ps.setInt(13, alimento.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el lote a actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el lote.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM alimento_rescatado WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el lote a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el lote.", e);
        }
    }

    // Llena los 12 ? que comparten el INSERT y el UPDATE, en el mismo orden de las columnas.
    private void asignarParametros(PreparedStatement ps, AlimentoRescatado alimento) throws SQLException {
        ps.setInt(2, alimento.getLocal().getId());
        ps.setString(3, alimento.getCodigo());
        ps.setString(4, alimento.getNombre());
        ps.setInt(5, alimento.getPrecioBase());
        ps.setInt(6, alimento.getCantidad());
        ps.setInt(7, alimento.getHorasRestantes());
        ps.setString(8, alimento.getEstado());
        if (alimento instanceof PlatoPreparado plato) {
            ps.setInt(1, TIPO_PLATO);
            ps.setString(9, plato.getTipoDieta());
            ps.setBoolean(10, plato.isRequiereCalentado());
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.INTEGER);
        } else if (alimento instanceof ProductoEnvasado envasado) {
            ps.setInt(1, TIPO_ENVASADO);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BOOLEAN);
            ps.setString(11, envasado.getCategoria());
            ps.setInt(12, envasado.getDiasMargen());
        }
    }
}