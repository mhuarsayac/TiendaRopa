package dao.impl;

import dao.MovimientoStockDAO;
import models.MovimientoStockModel;
import models.VentaModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovimientoStockDAOImpl implements MovimientoStockDAO {

    @Override
    public boolean insertar(MovimientoStockModel p) {
        try (Connection cn = DatabaseConnector.getConnection()) {
            return insertar(cn, p);
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // insertar para la transaccion de venta/anulacion/ajuste: usa la conexion de la transaccion
    @Override
    public boolean insertar(Connection cn, MovimientoStockModel p) {
        String sql = "INSERT INTO movimiento_stock (id_variante, id_venta, tipo, cantidad, stock_resultante, fecha_hora, observacion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdVariante());
            if (p.getIdVenta() <= 0) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, p.getIdVenta());
            }
            ps.setString(3, p.getTipo());
            ps.setInt(4, p.getCantidad());
            ps.setInt(5, p.getStockResultante());
            ps.setString(6, p.getFecha());
            ps.setString(7, p.getObservacion());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<MovimientoStockModel> listarTodos() {
        List<MovimientoStockModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_stock";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new MovimientoStockModel(
                        rs.getInt("id_movimiento"),
                        rs.getInt("id_variante"),
                        rs.getInt("id_venta"),
                        rs.getString("tipo"),
                        rs.getInt("cantidad"),
                        rs.getInt("stock_resultante"),
                        rs.getString("fecha_hora"),
                        rs.getString("observacion")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public MovimientoStockModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM movimiento_stock WHERE id_movimiento = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new MovimientoStockModel(
                            rs.getInt("id_movimiento"),
                            rs.getInt("id_variante"),
                            rs.getInt("id_venta"),
                            rs.getString("tipo"),
                            rs.getInt("cantidad"),
                            rs.getInt("stock_resultante"),
                            rs.getString("fecha_hora"),
                            rs.getString("observacion")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(MovimientoStockModel c) {
        String sql = "UPDATE movimiento_stock SET cantidad = ?, stock_resultante = ?, fecha_hora = ?, " +
                "observacion = ? WHERE id_movimiento = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, c.getCantidad());
            ps.setInt(2, c.getStockResultante());
            ps.setString(3, c.getFecha());
            ps.setString(4, c.getObservacion());
            ps.setInt(5, c.getIdMovimiento());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM movimiento_stock WHERE id_movimiento = ?";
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
