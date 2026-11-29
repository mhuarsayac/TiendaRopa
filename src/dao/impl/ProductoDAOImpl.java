package dao.impl;

import dao.ProductoDAO;
import models.CrearProducto;
import models.NivelClienteModel;
import models.ProductoModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {
    @Override
    public boolean insertar(ProductoModel p) {
        String sql = "INSERT INTO producto (codigo, nombre, descripcion, precio, id_genero, id_categoria, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getIdGenero());
            ps.setInt(6, p.getIdCategoria());
            ps.setString(7, p.getActivo());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<ProductoModel> listarTodos() {
        List<ProductoModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto";

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProductoModel producto = CrearProducto.crear(
                        rs.getInt("id_producto"),
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio"),
                        rs.getInt("id_genero"),
                        rs.getInt("id_categoria"),
                        rs.getString("activo")
                );

                if (producto != null) {
                    lista.add(producto);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public ProductoModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductoModel producto = CrearProducto.crear(
                            rs.getInt("id_producto"),
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("descripcion"),
                            rs.getDouble("precio"),
                            rs.getInt("id_genero"),
                            rs.getInt("id_categoria"),
                            rs.getString("activo")
                    );

                    if (producto != null) {
                        return producto;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(ProductoModel c) {
        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, precio = ? WHERE id_producto = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setDouble(3, c.getPrecio());
            ps.setInt(4, c.getIdProducto());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setInt(1, codigo);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean existenProductosDisponibles() {
        String sql = """
                SELECT COUNT(*)
                FROM producto p
                INNER JOIN variante_producto vp
                    ON p.id_producto = vp.id_producto
                WHERE p.activo = 'S'
                  AND vp.stock > 0
                """;

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                //obten el resultado de la primera columna y verifica que sea mayor a 0
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar productos disponibles: " + e.getMessage());
        }

        return false;
    }
}
