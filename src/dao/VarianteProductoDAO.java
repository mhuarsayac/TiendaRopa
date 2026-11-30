package dao;

import models.ProductoVentaModel;
import models.VarianteProductoModel;

import java.sql.Connection;

public interface VarianteProductoDAO extends GenericDAO<VarianteProductoModel, Integer> {
    ProductoVentaModel buscarParaVenta(int idVariante);
    boolean descontarStock(int idVariante, int cantidad);
    boolean descontarStock(Connection cn, int idVariante, int cantidad);
    /** Suma stock (anulación de venta / ingreso) dentro de una transacción. */
    boolean reponerStock(Connection cn, int idVariante, int cantidad);
    /** Stock actual leído con la misma conexión de la transacción (ve sus propios cambios sin commit). */
    int obtenerStock(Connection cn, int idVariante);
}
