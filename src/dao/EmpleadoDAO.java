package dao;

import models.EmpleadoModel;

public interface EmpleadoDAO extends GenericDAO<EmpleadoModel, String>{
    EmpleadoModel buscarPorIdUsuario(int idUsuario);
    /** Siguiente código libre con formato EMP-0001. */
    String siguienteIdEmpleado();
}