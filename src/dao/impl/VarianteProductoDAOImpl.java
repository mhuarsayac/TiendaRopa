package dao.impl;

import dao.VarianteProductoDAO;
import models.ProductoVentaModel;
import models.VarianteProductoModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VarianteProductoDAOImpl implements VarianteProductoDAO {
    @Override
    public boolean insertar(VarianteProductoModel p) {
        String sql = "INSERT INTO variante_producto (id_producto, talla, color, stock) VALUES (?, ?, ?, ?)";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdProducto());
            ps.setString(2, p.getTalla());
            ps.setString(3, p.getColor());
            ps.setInt(4, p.getStock());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<VarianteProductoModel> listarTodos() {
        List<VarianteProductoModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM variante_producto";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new VarianteProductoModel(
                            rs.getInt("id_variante"),
                            rs.getInt("id_producto"),
                            rs.getString("talla"),
                            rs.getString("color"),
                            rs.getInt("stock")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public VarianteProductoModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM variante_producto WHERE id_variante = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new VarianteProductoModel(
                            rs.getInt("id_variante"),
                            rs.getInt("id_producto"),
                            rs.getString("talla"),
                            rs.getString("color"),
                            rs.getInt("stock")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(VarianteProductoModel c) {
        String sql = "UPDATE variante_producto SET talla = ?, color = ?, stock = ? WHERE id_variante = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getTalla());
            ps.setString(2, c.getColor());
            ps.setInt(3, c.getStock());
            ps.setInt(4, c.getIdVariante());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM variante_producto WHERE id_variante = ?";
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

    @Override
    public ProductoVentaModel buscarParaVenta(int idVariante) {
        String sql = """
                SELECT
                    vp.id_variante,
                    vp.id_producto,
                    p.nombre AS nombre_producto,
                    vp.talla,
                    vp.color,
                    p.precio,
                    vp.stock
                FROM variante_producto vp
                INNER JOIN producto p
                    ON vp.id_producto = p.id_producto
                WHERE vp.id_variante = ?
                  AND p.activo = 'S'
                """;

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idVariante);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProductoVentaModel(
                            rs.getInt("id_variante"),
                            rs.getInt("id_producto"),
                            rs.getString("nombre_producto"),
                            rs.getString("talla"),
                            rs.getString("color"),
                            rs.getDouble("precio"),
                            rs.getInt("stock")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar producto para venta: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean descontarStock(int idVariante, int cantidad) {
        String sql = """
                UPDATE variante_producto
                SET stock = stock - ?
                WHERE id_variante = ?
                  AND stock >= ?
                """;

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, idVariante);
            ps.setInt(3, cantidad);

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al descontar stock: " + e.getMessage());
            return false;
        }
    }

    // descontarStock para la transaccion donde usaran la misma conexion que insertar venta y detalle_venta
    @Override
    public boolean descontarStock(Connection cn, int idVariante, int cantidad) {

        String sql = """
                UPDATE variante_producto
                SET stock = stock - ?
                WHERE id_variante = ?
                  AND stock >= ?
                """;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, idVariante);
            ps.setInt(3, cantidad);

            int filasAfectadas = ps.executeUpdate();

            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al descontar stock: " + e.getMessage(), e
            );
        }
    }

    @Override
    public boolean reponerStock(Connection cn, int idVariante, int cantidad) {
        String sql = "UPDATE variante_producto SET stock = stock + ? WHERE id_variante = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idVariante);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al reponer stock: " + e.getMessage(), e);
        }
    }

    @Override
    public int obtenerStock(Connection cn, int idVariante) {
        String sql = "SELECT stock FROM variante_producto WHERE id_variante = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVariante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("stock") : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al leer stock: " + e.getMessage(), e);
        }
    }
}
