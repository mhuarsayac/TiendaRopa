package dao;

import models.PersonaModel;

import java.sql.SQLException;
import java.util.List;

public interface PersonaDAO {
    boolean insertar(PersonaModel personaModel);
    /** Siguiente código libre con formato PER-0001 (la tabla persona la comparten empleados y clientes). */
    String siguienteIdPersona();
    //List<PersonaModel> listartodos();
    //PersonaModel buscarPersona(int idPersona);
    //boolean actualizarPersona(PersonaModel personaModel);

}
