package dao;

import models.ProductoVentaModel;
import models.VarianteProductoModel;

import java.sql.Connection;

public interface VarianteProductoDAO extends GenericDAO<VarianteProductoModel, Integer> {
    ProductoVentaModel buscarParaVenta(int idVariante);
    boolean descontarStock(int idVariante, int cantidad);
    boolean descontarStock(Connection cn, int idVariante, int cantidad);
}
