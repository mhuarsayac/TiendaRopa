package dao.impl;

import dao.VentaDAO;
import models.BonoModel;
import models.VentaModel;
import services.DatabaseConnector;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAOImpl implements VentaDAO {

    @Override
    public boolean insertar(VentaModel p) {
        String sql = "INSERT INTO venta (id_empleado, id_cliente, fecha_hora, total, estado) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getIdEmpleado());
            ps.setString(2, p.getIdCliente());
            ps.setString(3, p.getFechaHora());
            ps.setDouble(4, p.getTotal());
            ps.setString(5, p.getEstado());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<VentaModel> listarTodos() {
        List<VentaModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM venta";

        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new VentaModel(
                        rs.getInt("id_venta"),
                        rs.getString("id_empleado"),
                        rs.getString("id_cliente"),
                        rs.getString("fecha_hora"),
                        rs.getDouble("total"),
                        rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public VentaModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM venta WHERE id_venta = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setInt(1, codigo);

            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return new VentaModel(
                            rs.getInt("id_venta"),
                            rs.getString("id_empleado"),
                            rs.getString("id_cliente"),
                            rs.getString("fecha_hora"),
                            rs.getDouble("total"),
                            rs.getString("estado")
                    );
                }
            }


        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(VentaModel c) {
        try (Connection cn = DatabaseConnector.getConnection()) {
            return actualizar(cn, c);
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    // actualizar para la transaccion de anulacion (misma conexion que la reposicion de stock)
    @Override
    public boolean actualizar(Connection cn, VentaModel c) {
        String sql = "UPDATE venta SET total = ?, estado = ? WHERE id_venta = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setDouble(1, c.getTotal());
            ps.setString(2, c.getEstado());
            ps.setInt(3, c.getIdVenta());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM venta WHERE id_venta = ?";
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
    public List<VentaModel> listarVentasPorIdEmpleado(String idEmpleado) {
        List<VentaModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM venta WHERE id_empleado = ?";
        try (Connection cn = DatabaseConnector.getConnection()) {
            if (cn == null) {
                return null;
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, idEmpleado);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new VentaModel(
                                rs.getInt("id_venta"),
                                rs.getString("id_empleado"),
                                rs.getString("id_cliente"),
                                rs.getString("fecha_hora"),
                                rs.getDouble("total"),
                                rs.getString("estado")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.print("Error al iniciar sesion: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<BonoModel> consultarBonos(String idEmpleado, int anio, int mes) {
        List<BonoModel> lista = new ArrayList<>();
        String sql = "{CALL sp_consultar_bonos(?, ?, ?)}";

        try (Connection cn = DatabaseConnector.getConnection();
             CallableStatement cs = cn.prepareCall(sql)) {

            cs.setString(1, idEmpleado);
            cs.setInt(2, anio);
            cs.setInt(3, mes);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new BonoModel(
                            rs.getString("id_empleado"),
                            rs.getString("empleado"),
                            rs.getInt("cantidad_ventas"),
                            rs.getDouble("total_ventas"),
                            rs.getDouble("bono")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar bonos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public int insertarYObtenerId(VentaModel p) {
        String sql = """
            INSERT INTO venta
            (id_empleado, id_cliente, fecha_hora, total, estado)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection cn = DatabaseConnector.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getIdEmpleado());
            ps.setString(2, p.getIdCliente());
            ps.setString(3, p.getFechaHora());
            ps.setDouble(4, p.getTotal());
            ps.setString(5, p.getEstado());

            ps.executeUpdate();

            String sqlId = "SELECT LAST_INSERT_ID()";

            try (PreparedStatement psId = cn.prepareStatement(sqlId);
                 ResultSet rs = psId.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar venta: " + e.getMessage());
        }

        return -1;
    }

    @Override
    public int insertarYObtenerId(Connection cn, VentaModel p) {
        String sql = """
            INSERT INTO venta
            (id_empleado, id_cliente, fecha_hora, total, estado)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getIdEmpleado());
            ps.setString(2, p.getIdCliente());
            ps.setString(3, p.getFechaHora());
            ps.setDouble(4, p.getTotal());
            ps.setString(5, p.getEstado());

            ps.executeUpdate();

            String sqlId = "SELECT LAST_INSERT_ID()";

            try (PreparedStatement psId = cn.prepareStatement(sqlId);
                 ResultSet rs = psId.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al insertar venta: " + e.getMessage());
        }

        return -1;
    }
}
