package dao.impl;

import dao.NivelClienteDAO;
import models.NivelClienteModel;
import models.VentaModel;
import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NivelClienteDAOImpl implements NivelClienteDAO {
    @Override
    public boolean insertar(NivelClienteModel p) {
        String sql = "INSERT INTO nivel_cliente (nombre, monto_minimo) VALUES (?, ?)";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getMontoMinimo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<NivelClienteModel> listarTodos() {
        List<NivelClienteModel> lista = new ArrayList<>();
        String sql = "SELECT * FROM nivel_cliente";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new NivelClienteModel(
                        rs.getInt("id_nivel_cliente"),
                        rs.getString("nombre"),
                        rs.getDouble("monto_minimo")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public NivelClienteModel buscarPorCodigo(Integer codigo) {
        String sql = "SELECT * FROM nivel_cliente WHERE id_nivel_cliente = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NivelClienteModel(
                            rs.getInt("id_nivel_cliente"),
                            rs.getString("nombre"),
                            rs.getDouble("monto_minimo")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(NivelClienteModel c) {
        String sql = "UPDATE nivel_cliente SET nombre = ?, monto_minimo = ? WHERE id_nivel_cliente = ?";
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setDouble(2, c.getMontoMinimo());
            ps.setInt(3, c.getIdNivelCliente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer codigo) {
        String sql = "DELETE FROM nivel_cliente WHERE id_nivel_cliente = ?";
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
