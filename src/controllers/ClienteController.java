package controllers;

import dao.ClienteDAO;
import dao.EmpleadoDAO;
import dao.NivelClienteDAO;
import dao.PersonaDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.EmpleadoDAOImpl;
import dao.impl.NivelClienteDAOImpl;
import dao.impl.PersonaDAOImpl;
import models.ClienteModel;
import models.NivelClienteModel;
import models.PersonaModel;
import utils.NegocioException;
import utils.Validador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ClienteController {

    /** Nivel con el que nace todo cliente nuevo (REGULAR, monto_minimo 0). */
    public static final String NIVEL_INICIAL = "1";

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final NivelClienteDAO nivelClienteDAO = new NivelClienteDAOImpl();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();
    private final PersonaDAO personaDAO = new PersonaDAOImpl();

    /** Reglas de datos de cliente (únicas, compartidas por consola y UI). Devuelve el error o null si todo está bien. */
    private String errorDatosCliente(String idPersona, String dni, String primerNombre,
                                     String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                                     String codigoPostal, String telefono, String correo,
                                     String idCliente, String idNivelCliente, LocalDate fechaRegistro) {
        if (!Validador.esIdPersona(idPersona) || !Validador.esIdCliente(idCliente)) {
            return "Formato de ID inválido (use PER-0001 y CLI-0001).";
        }
        if (!Validador.esDni(dni)) {
            return "DNI inválido (debe tener 8 dígitos).";
        }
        if (!Validador.esSoloLetras(primerNombre) || !Validador.esSoloLetrasOpcional(segundoNombre)
                || !Validador.esSoloLetras(apellidoPaterno) || !Validador.esSoloLetrasOpcional(apellidoMaterno)) {
            return "Nombres y apellidos solo deben contener letras.";
        }
        if (!Validador.esCodigoPostalOpcional(codigoPostal) || !Validador.esTelefonoOpcional(telefono)
                || !Validador.esCorreoOpcional(correo)) {
            return "Código postal, teléfono o correo con formato inválido.";
        }
        if (!Validador.noVacio(idNivelCliente) || !idNivelCliente.trim().matches("\\d+") || !Validador.esFechaNoFutura(fechaRegistro)) {
            return "Nivel de cliente o fecha de registro inválidos.";
        }
        return null;
    }

    private boolean validarDatosCliente(String idPersona, String dni, String primerNombre,
                                        String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                                        String codigoPostal, String telefono, String correo,
                                        String idCliente, String idNivelCliente, LocalDate fechaRegistro) {
        String error = errorDatosCliente(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno,
                apellidoMaterno, codigoPostal, telefono, correo, idCliente, idNivelCliente, fechaRegistro);
        if (error != null) {
            System.out.println(error);
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ operaciones para la UI

    /**
     * Registra un cliente nuevo generando sus códigos (PER-/CLI-) y con nivel inicial.
     * Lo pueden usar VENDEDOR y ADMINISTRADOR (el vendedor lo necesita para continuar una venta).
     */
    public ClienteModel registrarNuevo(String dni, String primerNombre, String segundoNombre,
                                       String apellidoPaterno, String apellidoMaterno, String direccion,
                                       String distrito, String codigoPostal, String telefono,
                                       String correo) throws NegocioException {
        String idPersona = personaDAO.siguienteIdPersona();
        String idCliente = clienteDAO.siguienteIdCliente();
        if (idPersona == null || idCliente == null) {
            throw new NegocioException("No se pudo generar el código del cliente (revisa la conexión a la base de datos).");
        }
        // Los campos opcionales vacíos se guardan como NULL (teléfono y correo son UNIQUE en la BD)
        segundoNombre = nullSiVacio(segundoNombre);
        apellidoMaterno = nullSiVacio(apellidoMaterno);
        direccion = nullSiVacio(direccion);
        distrito = nullSiVacio(distrito);
        codigoPostal = nullSiVacio(codigoPostal);
        telefono = nullSiVacio(telefono);
        correo = nullSiVacio(correo);
        LocalDate hoy = LocalDate.now();

        String error = errorDatosCliente(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno,
                apellidoMaterno, codigoPostal, telefono, correo, idCliente, NIVEL_INICIAL, hoy);
        if (error != null) {
            throw new NegocioException(error);
        }
        if (distrito != null && !Validador.esSoloLetras(distrito)) {
            throw new NegocioException("El distrito solo debe contener letras.");
        }

        // DNI, teléfono y correo son únicos en toda la tabla persona (clientes y empleados):
        // se avisa con un mensaje claro antes de tocar la BD
        List<PersonaModel> personas = new ArrayList<>(nn(clienteDAO.listarTodos()));
        personas.addAll(nn(empleadoDAO.listarTodos()));
        for (PersonaModel existente : personas) {
            String quien = existente instanceof ClienteModel
                    ? "el cliente " + ((ClienteModel) existente).getId_cliente()
                    : "un empleado de la tienda";
            if (dni.trim().equals(existente.getDni())) {
                throw new NegocioException("Ese DNI ya está registrado a nombre de " + existente.getNombreCompleto()
                        + " (" + quien + ").");
            }
            if (telefono != null && telefono.trim().equals(existente.getTelefono())) {
                throw new NegocioException("Ese teléfono ya pertenece a " + quien + ".");
            }
            if (correo != null && correo.trim().equalsIgnoreCase(existente.getCorreo())) {
                throw new NegocioException("Ese correo ya pertenece a " + quien + ".");
            }
        }

        ClienteModel cliente = new ClienteModel(
                idPersona, dni.trim(), primerNombre.trim(), trimONull(segundoNombre),
                apellidoPaterno.trim(), trimONull(apellidoMaterno), trimONull(direccion), trimONull(distrito),
                trimONull(codigoPostal), trimONull(telefono), trimONull(correo),
                idCliente, idPersona, NIVEL_INICIAL, hoy);
        if (!clienteDAO.insertar(cliente)) {
            throw new NegocioException("No se pudo registrar el cliente. Revisa que el DNI, teléfono y correo no estén registrados en el sistema.");
        }
        return cliente;
    }

    /** Busca por código, DNI o nombre (texto vacío = todos). */
    public List<ClienteModel> buscar(String texto) {
        String q = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        List<ClienteModel> res = new ArrayList<>();
        for (ClienteModel c : nn(clienteDAO.listarTodos())) {
            String hay = (c.getId_cliente() + " " + c.getDni() + " " + c.getPrimerNombre() + " "
                    + c.getSegundoNombre() + " " + c.getApellidoPaterno() + " " + c.getApellidoMaterno())
                    .toLowerCase(Locale.ROOT);
            if (q.isEmpty() || hay.contains(q)) res.add(c);
        }
        return res;
    }

    /** id_cliente -> nombre, para mostrar nombres en vez de códigos en las tablas. */
    public Map<String, String> nombresDeClientes() {
        Map<String, String> m = new HashMap<>();
        for (ClienteModel c : nn(clienteDAO.listarTodos())) m.put(c.getId_cliente(), c.getNombreCompleto());
        return m;
    }

    public Map<String, String> nombresDeNivel() {
        Map<String, String> m = new HashMap<>();
        for (NivelClienteModel n : nn(nivelClienteDAO.listarTodos())) m.put(String.valueOf(n.getIdNivelCliente()), n.getNombre());
        return m;
    }

    private static String nullSiVacio(String t) {
        return t == null || t.trim().isEmpty() ? null : t;
    }

    private static String trimONull(String t) {
        return t == null ? null : t.trim();
    }

    private static <T> List<T> nn(List<T> l) {
        return l == null ? new ArrayList<T>() : l;
    }

    // ------------------------------------------------------------------ operaciones de consola

    public void registrar(String idPersona, String dni, String primerNombre,
                          String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                          String direccion, String distrito, String codigoPostal,
                          String telefono, String correo,
                          String idCliente, String idNivelCliente, LocalDate fechaRegistro) {
        if (!validarDatosCliente(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno, apellidoMaterno,
                codigoPostal, telefono, correo, idCliente, idNivelCliente, fechaRegistro)) {
            return;
        }
        ClienteModel cliente = new ClienteModel(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idCliente, idPersona, idNivelCliente, fechaRegistro
        );

        if (clienteDAO.insertar(cliente)) {
            System.out.println("Cliente registrado.");
        } else {
            System.out.println("No se pudo registrar el cliente.");
        }
    }

    public void mostrarTodos() {
        List<ClienteModel> lista = clienteDAO.listarTodos();

        if (lista.isEmpty()) {
            System.out.println("No hay clientes registrados.");
        } else {
            for (ClienteModel cliente : lista) {
                imprimir(cliente);
            }
        }
    }

    public void mostrarPorId(String idCliente) {
        if (!Validador.noVacio(idCliente)) {
            System.out.println("ID de cliente inválido.");
            return;
        }
        ClienteModel cliente = clienteDAO.buscarPorCodigo(idCliente);

        if (cliente == null) {
            System.out.println("No se encontró el cliente.");
        } else {
            imprimir(cliente);
        }
    }

    public void actualizar(String idPersona, String dni, String primerNombre,
                           String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                           String direccion, String distrito, String codigoPostal,
                           String telefono, String correo,
                           String idCliente, String idNivelCliente, LocalDate fechaRegistro) {
        if (!validarDatosCliente(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno, apellidoMaterno,
                codigoPostal, telefono, correo, idCliente, idNivelCliente, fechaRegistro)) {
            return;
        }
        ClienteModel cliente = new ClienteModel(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idCliente, idPersona, idNivelCliente, fechaRegistro
        );

        if (clienteDAO.actualizar(cliente)) {
            System.out.println("Cliente actualizado.");
        } else {
            System.out.println("No se pudo actualizar el cliente.");
        }
    }

    public void eliminar(String idCliente) {
        if (!Validador.noVacio(idCliente)) {
            System.out.println("ID de cliente inválido.");
            return;
        }
        if (clienteDAO.eliminar(idCliente)) {
            System.out.println("Cliente eliminado.");
        } else {
            System.out.println("No se pudo eliminar el cliente.");
        }
    }

    private void imprimir(ClienteModel cliente) {
        System.out.println(cliente.getId_cliente() + " | " + cliente.getDni() + " | "
                + cliente.getPrimerNombre() + " " + cliente.getApellidoPaterno() + " | "
                + "Nivel " + cliente.getId_nivel_cliente() + " | " + cliente.getFechaRegistro());
    }

    /** Corrige los datos de contacto de un cliente. Solo ADMINISTRADOR (el vendedor solo registra clientes nuevos). */
    public void actualizarContacto(models.EmpleadoModel actor, String idCliente, String direccion, String distrito,
                                   String telefono, String correo) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede modificar los datos de un cliente.");
        }
        ClienteModel c = null;
        for (ClienteModel x : nn(clienteDAO.listarTodos())) {
            if (x.getId_cliente().equals(idCliente)) c = x;
        }
        if (c == null) throw new NegocioException("El cliente ya no existe.");
        telefono = nullSiVacio(telefono);
        correo = nullSiVacio(correo);
        if (!Validador.esTelefonoOpcional(telefono) || !Validador.esCorreoOpcional(correo)) {
            throw new NegocioException("Teléfono (9 dígitos) o correo con formato inválido.");
        }
        distrito = nullSiVacio(distrito);
        if (distrito != null && !Validador.esSoloLetras(distrito)) throw new NegocioException("El distrito solo debe contener letras.");
        List<PersonaModel> personas = new ArrayList<>(nn(clienteDAO.listarTodos()));
        personas.addAll(nn(empleadoDAO.listarTodos()));
        for (PersonaModel p : personas) {
            if (p.getIdPersona().equals(c.getIdPersona())) continue;
            if (telefono != null && telefono.trim().equals(p.getTelefono())) throw new NegocioException("Ese teléfono ya pertenece a otra persona.");
            if (correo != null && correo.trim().equalsIgnoreCase(p.getCorreo())) throw new NegocioException("Ese correo ya pertenece a otra persona.");
        }
        c.setDireccion(trimONull(nullSiVacio(direccion)));
        c.setDistrito(trimONull(distrito));
        c.setTelefono(trimONull(telefono));
        c.setCorreo(trimONull(correo));
        if (!clienteDAO.actualizar(c)) throw new NegocioException("No se pudo actualizar el cliente.");
    }
}
