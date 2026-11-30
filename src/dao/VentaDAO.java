package dao;

import models.BonoModel;
import models.VentaModel;

import java.sql.Connection;
import java.util.List;

public interface VentaDAO extends GenericDAO<VentaModel, Integer> {
    List<VentaModel> listarVentasPorIdEmpleado(String idEmpleado);
    List<BonoModel> consultarBonos(String idEmpleado, int anio, int mes);
    int insertarYObtenerId(VentaModel p);
    int insertarYObtenerId(Connection cn, VentaModel p);
    boolean actualizar(Connection cn, VentaModel venta);
}
