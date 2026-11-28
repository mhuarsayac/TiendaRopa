package dao;

import models.DetalleVentaModel;

import java.sql.Connection;

public interface DetalleVentaDAO extends GenericDAO<DetalleVentaModel, Integer> {
    boolean insertar(Connection cn, DetalleVentaModel producto);
}
