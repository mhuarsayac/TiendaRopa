package dao;

import models.ProductoModel;

public interface ProductoDAO extends GenericDAO<ProductoModel, Integer> {
    boolean existenProductosDisponibles();
}
