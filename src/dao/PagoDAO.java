package dao;

import models.PagoModel;

public interface PagoDAO extends GenericDAO<PagoModel, Integer> {
    boolean insertar(java.sql.Connection cn, PagoModel pago);
}
