package dao.impl;

import dao.ReclamoDAO;
import models.DetalleVentaModel;
import models.ReclamoModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReclamoDAOImpl implements ReclamoDAO {

    @Override
    public boolean insertar(ReclamoModel p) {
        String sql = "INSERT INTO reclamo (id_cliente, id_venta, id_empleado_registro, id_empleado_resolucion, " +
                "tipo, descripcion, fecha_registro, estado, respuesta, fecha_resolucion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getIdCliente());
            if (p.getIdVenta() <= 0) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, p.getIdVenta());
            }
            ps.setString(3, p.getIdEmpleadoRegistro());
            if (p.getIdEmpleadoResolucion() == null || p.getIdEmpleadoResolucion().isBlank()) {
                ps.setNull(4, java.sql.Types.VARCHAR);
            } else {
                ps.setString(4, p.getIdEmpleadoResolucion());
            }
            ps.setString(5, p.getTipo());
            ps.setString(6, p.getDescripcion());
            ps.setString(7, p.getFechaRegistro());
            ps.setString(8, p.getEstado());
            if (p.getRespuesta() == null || p.getRespuesta().isBlank()) {
                ps.setNull(9, java.sql.Types.VARCHAR);
            } else {
                ps.setString(9, p.getRespuesta());
            }
            if (p.getFechaResolucion() == null || p.getFechaResolucion().isBlank()) {
                ps.setNull(10, java.sql.Types.VARCHAR);
            } else {
                ps.setString(10, p.getFechaResolucion());
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<ReclamoModel> listarTodos() {
        List<ReclamoModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM reclamo";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ReclamoModel(
                        rs.getInt("id_reclamo"),
                        rs.getString("id_cliente"),
                        rs.getInt("id_venta"),
                        rs.getString("id_empleado_registro"),
                        rs.getString("id_empleado_resolucion"),
                        rs.getString("tipo"),
                        rs.getString("descripcion"),
                        rs.getString("fecha_registro"),
                        rs.getString("estado"),
                        rs.getString("respuesta"),
                        rs.getString("fecha_resolucion")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public ReclamoModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM reclamo WHERE id_reclamo = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ReclamoModel(
                            rs.getInt("id_reclamo"),
                            rs.getString("id_cliente"),
                            rs.getInt("id_venta"),
                            rs.getString("id_empleado_registro"),
                            rs.getString("id_empleado_resolucion"),
                            rs.getString("tipo"),
                            rs.getString("descripcion"),
                            rs.getString("fecha_registro"),
                            rs.getString("estado"),
                            rs.getString("respuesta"),
                            rs.getString("fecha_resolucion")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(ReclamoModel c) {
        String sql = "UPDATE reclamo SET tipo = ?, descripcion = ?, id_empleado_resolucion = ?, estado = ?, respuesta = ?, fecha_resolucion = ? WHERE id_reclamo = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getTipo());
            ps.setString(2, c.getDescripcion());
            if (c.getIdEmpleadoResolucion() == null || c.getIdEmpleadoResolucion().isBlank()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, c.getIdEmpleadoResolucion());
            }
            ps.setString(4, c.getEstado());
            if (c.getRespuesta() == null || c.getRespuesta().isBlank()) {
                ps.setNull(5, java.sql.Types.VARCHAR);
            } else {
                ps.setString(5, c.getRespuesta());
            }
            if (c.getFechaResolucion() == null || c.getFechaResolucion().isBlank()) {
                ps.setNull(6, java.sql.Types.VARCHAR);
            } else {
                ps.setString(6, c.getFechaResolucion());
            }
            ps.setInt(7, c.getIdReclamo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM reclamo WHERE id_reclamo = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }
}
