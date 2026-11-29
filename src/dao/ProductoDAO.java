package dao;

import models.ProductoModel;
import models.ReporteDesempenoProductoModel;

import java.util.List;

public interface ProductoDAO extends GenericDAO<ProductoModel, Integer> {
    boolean existenProductosDisponibles();
    List<ReporteDesempenoProductoModel> consultarReporteDesempeno(Integer idCategoria);
}
