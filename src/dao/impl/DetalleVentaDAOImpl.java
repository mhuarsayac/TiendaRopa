package dao.impl;

import dao.DetalleVentaDAO;
import models.DetalleVentaModel;
import models.VentaModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAOImpl implements DetalleVentaDAO {
    @Override
    public boolean insertar(DetalleVentaModel p) {
        String sql = "INSERT INTO detalle_venta (id_venta, id_variante, " +
                "cantidad, precio_unitario, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdVenta());
            ps.setInt(2, p.getIdVariante());
            ps.setInt(3, p.getCantidad());
            ps.setDouble(4, p.getPrecioUnitario());
            ps.setDouble(5, p.getSubtotal());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // insertar para la transaccion donde usaran la misma conexion que descontarStock y insertar venta
    @Override
    public boolean insertar(Connection cn, DetalleVentaModel p) {
        String sql = "INSERT INTO detalle_venta (id_venta, id_variante, " +
                "cantidad, precio_unitario, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdVenta());
            ps.setInt(2, p.getIdVariante());
            ps.setInt(3, p.getCantidad());
            ps.setDouble(4, p.getPrecioUnitario());
            ps.setDouble(5, p.getSubtotal());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<DetalleVentaModel> listarTodos() {
        List<DetalleVentaModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM detalle_venta";

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new DetalleVentaModel(
                        rs.getInt("id_detalle"),
                        rs.getInt("id_venta"),
                        rs.getInt("id_variante"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("subtotal")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public DetalleVentaModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM detalle_venta WHERE id_detalle = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DetalleVentaModel(
                            rs.getInt("id_detalle"),
                            rs.getInt("id_venta"),
                            rs.getInt("id_variante"),
                            rs.getInt("cantidad"),
                            rs.getDouble("precio_unitario"),
                            rs.getDouble("subtotal")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(DetalleVentaModel c) {
        String sql = "UPDATE detalle_venta SET cantidad = ?, precio_unitario = ?, subtotal = ? WHERE id_detalle = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, c.getCantidad());
            ps.setDouble(2, c.getPrecioUnitario());
            ps.setDouble(3, c.getSubtotal());
            ps.setInt(4, c.getIdDetalle());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM detalle_venta WHERE id_detalle = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }
}
