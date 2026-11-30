package dao;

import models.MovimientoStockModel;

public interface MovimientoStockDAO extends GenericDAO<MovimientoStockModel, Integer> {
    boolean insertar(java.sql.Connection cn, MovimientoStockModel movimiento);
}
