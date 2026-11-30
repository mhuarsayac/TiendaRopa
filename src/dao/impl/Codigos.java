package dao.impl;

import services.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Genera el siguiente código con formato PREFIJO-0001 (persona, empleado y cliente usan VARCHAR, no AUTO_INCREMENT). */
final class Codigos {
    private Codigos() { }

    /** @param tabla tabla y @param columna columna del código; @param prefijo p. ej. "CLI-". Devuelve null si falla la BD. */
    static String siguiente(String tabla, String columna, String prefijo) {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(" + columna + ", " + (prefijo.length() + 1)
                + ") AS UNSIGNED)), 0) + 1 FROM " + tabla;
        try (Connection cn = DatabaseConnector.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return String.format("%s%04d", prefijo, rs.getInt(1));
            }
        } catch (SQLException error) {
            System.out.println("Error al generar el siguiente código: " + error.getMessage());
        }
        return null;
    }
}
