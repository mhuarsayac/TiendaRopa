package dao;

import models.ProductoVentaModel;
import models.VarianteProductoModel;

public interface VarianteProductoDAO extends GenericDAO<VarianteProductoModel, Integer> {
    ProductoVentaModel buscarParaVenta(int idVariante);
}
