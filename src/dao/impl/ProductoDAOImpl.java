package dao.impl;

import dao.ProductoDAO;
import models.CrearProducto;
import models.NivelClienteModel;
import models.ProductoModel;
import models.ReporteDesempenoProductoModel;
import services.DatabaseConnector;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {
    @Override
    public boolean insertar(ProductoModel p) {
        String sql = "INSERT INTO producto (codigo, nombre, descripcion, precio, id_genero, id_categoria, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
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
        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, precio = ?, activo = ? WHERE id_producto = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setDouble(3, c.getPrecio());
            ps.setString(4, c.getActivo());
            ps.setInt(5, c.getIdProducto());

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

    @Override
    public List<ReporteDesempenoProductoModel> consultarReporteDesempeno(Integer idCategoria) {
        List<ReporteDesempenoProductoModel> lista = new ArrayList<>();
        String sql = "{CALL sp_reporte_desempeno_productos(?)}";

        try (Connection cn = DatabaseConnector.getConnection();
             CallableStatement cs = cn.prepareCall(sql)) {

            if (idCategoria == null || idCategoria <= 0) {
                cs.setNull(1, Types.INTEGER);
            } else {
                cs.setInt(1, idCategoria);
            }

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ReporteDesempenoProductoModel(
                            rs.getInt("id_producto"),
                            rs.getString("codigo"),
                            rs.getString("producto"),
                            rs.getString("categoria"),
                            rs.getString("genero"),
                            rs.getDouble("precio_lista"),
                            rs.getInt("total_variantes"),
                            rs.getInt("stock_total"),
                            rs.getInt("unidades_vendidas"),
                            rs.getDouble("ingresos_generados"),
                            rs.getString("estado_inventario"),
                            rs.getString("clasificacion_ventas"),
                            rs.getString("participacion_ingresos")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar reporte de desempeño de productos: " + e.getMessage());
        }
        return lista;
    }
}
