package dao;

import models.ClienteModel;

public interface ClienteDAO extends GenericDAO<ClienteModel, String>{
    /** Siguiente código libre con el formato CLI-0001. */
    String siguienteIdCliente();

}
