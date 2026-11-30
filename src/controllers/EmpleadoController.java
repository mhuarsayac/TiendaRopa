package controllers;

import dao.EmpleadoDAO;
import dao.PersonaDAO;
import dao.UsuarioDAO;
import dao.impl.EmpleadoDAOImpl;
import dao.impl.PersonaDAOImpl;
import dao.impl.UsuarioDAOImpl;
import models.EmpleadoModel;
import models.UsuarioModel;
import utils.NegocioException;
import utils.Validador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EmpleadoController {

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final PersonaDAO personaDAO = new PersonaDAOImpl();

    private boolean validarDatosEmpleado(String idPersona, String dni, String primerNombre,
                                         String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                                         String direccion, String distrito, String codigoPostal,
                                         String telefono, String correo,
                                         String idEmpleado, int idUsuario, String tipo, double salario, double bono,
                                         LocalDate fechaContratacion, LocalDate fechaDespedida,
                                         String estado, String motivo) {
        if (!Validador.esIdPersona(idPersona) || !Validador.esIdEmpleado(idEmpleado)) {
            System.out.println("Formato de ID inválido (use PER-0001 y EMP-0001).");
            return false;
        }
        if (!Validador.esDni(dni)) {
            System.out.println("DNI inválido (debe tener 8 dígitos).");
            return false;
        }
        if (!Validador.esSoloLetras(primerNombre) || !Validador.esSoloLetrasOpcional(segundoNombre)
                || !Validador.esSoloLetras(apellidoPaterno) || !Validador.esSoloLetrasOpcional(apellidoMaterno)) {
            System.out.println("Nombres y apellidos solo deben contener letras.");
            return false;
        }
        if (!Validador.esCodigoPostalOpcional(codigoPostal) || !Validador.esTelefonoOpcional(telefono)
                || !Validador.esCorreoOpcional(correo)) {
            System.out.println("Código postal, teléfono o correo con formato inválido.");
            return false;
        }
        if (!Validador.esEnteroPositivo(idUsuario) || !Validador.estaEn(tipo, Validador.TIPOS_EMPLEADO)
                || !Validador.esPositivo(salario) || !Validador.esNoNegativo(bono)) {
            System.out.println("Datos laborales inválidos (verifique usuario, tipo, salario > 0 y bono >= 0).");
            return false;
        }
        if (!Validador.esCoherenteEstadoEmpleado(estado, fechaContratacion, fechaDespedida, motivo)) {
            System.out.println("Incoherencia entre estado, fecha de despedida y motivo:");
            System.out.println("  - ACTIVO: sin fecha de despedida ni motivo.");
            System.out.println("  - SUSPENDIDO: sin fecha de despedida y con motivo obligatorio.");
            System.out.println("  - DESPEDIDO: con fecha de despedida (>= contratación) y motivo obligatorio.");
            return false;
        }
        return true;
    }

    public void registrar(String idPersona, String dni, String primerNombre,
                          String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                          String direccion, String distrito, String codigoPostal,
                          String telefono, String correo,
                          String idEmpleado, int idUsuario, String tipo, double salario, double bono,
                          LocalDate fechaContratacion, LocalDate fechaDespedida,
                          String estado, String motivo) {
        if (!validarDatosEmpleado(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno, apellidoMaterno,
                direccion, distrito, codigoPostal, telefono, correo, idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo)) {
            return;
        }
        EmpleadoModel empleado = new EmpleadoModel(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo
        );

        if (empleadoDAO.insertar(empleado)) {
            System.out.println("Empleado registrado.");
        } else {
            System.out.println("No se pudo registrar el empleado.");
        }
    }

    public void mostrarTodos() {
        List<EmpleadoModel> lista = empleadoDAO.listarTodos();

        if (lista.isEmpty()) {
            System.out.println("No hay empleados registrados.");
        } else {
            for (EmpleadoModel empleado : lista) {
                imprimir(empleado);
            }
        }
    }

    public void mostrarPorId(String idEmpleado) {
        if (!Validador.noVacio(idEmpleado)) {
            System.out.println("ID de empleado inválido.");
            return;
        }
        EmpleadoModel empleado = empleadoDAO.buscarPorCodigo(idEmpleado);

        if (empleado == null) {
            System.out.println("No se encontró el empleado.");
        } else {
            imprimir(empleado);
        }
    }

    public void actualizar(String idPersona, String dni, String primerNombre,
                           String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                           String direccion, String distrito, String codigoPostal,
                           String telefono, String correo,
                           String idEmpleado, int idUsuario, String tipo, double salario, double bono,
                           LocalDate fechaContratacion, LocalDate fechaDespedida,
                           String estado, String motivo) {
        if (!validarDatosEmpleado(idPersona, dni, primerNombre, segundoNombre, apellidoPaterno, apellidoMaterno,
                direccion, distrito, codigoPostal, telefono, correo, idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo)) {
            return;
        }
        EmpleadoModel empleado = new EmpleadoModel(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo
        );

        if (empleadoDAO.actualizar(empleado)) {
            System.out.println("Empleado actualizado.");
        } else {
            System.out.println("No se pudo actualizar el empleado.");
        }
    }

    public void eliminar(String idEmpleado) {
        if (!Validador.noVacio(idEmpleado)) {
            System.out.println("ID de empleado inválido.");
            return;
        }
        if (empleadoDAO.eliminar(idEmpleado)) {
            System.out.println("Empleado eliminado.");
        } else {
            System.out.println("No se pudo eliminar el empleado.");
        }
    }

    private void imprimir(EmpleadoModel empleado) {
        System.out.println(empleado.getIdEmpleado() + " | " + empleado.getDni() + " | "
                + empleado.getPrimerNombre() + " " + empleado.getApellidoPaterno() + " | "
                + empleado.getTipo() + " | " + empleado.getEstado());
    }

    // ------------------------------------------------------------------ operaciones para la UI (solo ADMINISTRADOR)

    public List<EmpleadoModel> listar() {
        List<EmpleadoModel> lista = empleadoDAO.listarTodos();
        lista = lista == null ? new ArrayList<EmpleadoModel>() : new ArrayList<>(lista);
        lista.sort(Comparator.comparing(EmpleadoModel::getIdEmpleado));
        return lista;
    }

    /**
     * Cambia el estado respetando las reglas de la tabla empleado:
     * ACTIVO sin fecha ni motivo; SUSPENDIDO con motivo; DESPEDIDO con motivo y fecha de despedida.
     * Deja la cuenta de usuario coherente (activo = N si el empleado no está ACTIVO).
     */
    public void cambiarEstado(EmpleadoModel actor, String idEmpleado, String nuevoEstado, String motivo) throws NegocioException {
        exigirAdministrador(actor, "cambiar el estado de un empleado");
        if (!Validador.estaEn(nuevoEstado, Validador.ESTADOS_EMPLEADO)) throw new NegocioException("Estado no válido.");
        EmpleadoModel e = empleadoDAO.buscarPorCodigo(idEmpleado);
        if (e == null) throw new NegocioException("El empleado ya no existe.");
        if (e.getIdEmpleado().equals(actor.getIdEmpleado())) {
            throw new NegocioException("No puedes cambiar tu propio estado.");
        }
        if (Validador.estaEn(e.getEstado(), nuevoEstado)) {
            throw new NegocioException("El empleado ya está " + e.getEstado() + ".");
        }
        String estado = nuevoEstado.toUpperCase();
        String m = motivo == null ? "" : motivo.trim();
        if (m.length() > 200) throw new NegocioException("El motivo no puede superar los 200 caracteres.");

        if ("ACTIVO".equals(estado)) {
            e.setMotivo(null);
            e.setFechaDespedida(null);
        } else {
            if (m.isEmpty()) throw new NegocioException("Indica el motivo de la " + ("SUSPENDIDO".equals(estado) ? "suspensión." : "despedida."));
            e.setMotivo(m);
            if ("SUSPENDIDO".equals(estado)) {
                e.setFechaDespedida(null);
            } else {
                LocalDate hoy = LocalDate.now();
                LocalDate ingreso = e.getFechaContratacion();
                e.setFechaDespedida(ingreso != null && hoy.isBefore(ingreso) ? ingreso : hoy);
            }
        }
        e.setEstado(estado);
        if (!empleadoDAO.actualizar(e)) throw new NegocioException("No se pudo actualizar al empleado.");

        UsuarioModel u = usuarioDAO.buscarPorCodigo(e.getIdUsuario());
        if (u != null) {
            u.setActivo("ACTIVO".equals(estado) ? "S" : "N");
            if (!usuarioDAO.actualizar(u)) {
                throw new NegocioException("El estado se guardó, pero no se pudo actualizar la cuenta de usuario.");
            }
        }
    }

    public void actualizarSalarioYBono(EmpleadoModel actor, String idEmpleado, double salario, double bono) throws NegocioException {
        exigirAdministrador(actor, "modificar salarios y bonos");
        if (!Validador.esPositivo(salario)) throw new NegocioException("El salario debe ser mayor que 0.");
        if (!Validador.esNoNegativo(bono)) throw new NegocioException("El bono no puede ser negativo.");
        EmpleadoModel e = empleadoDAO.buscarPorCodigo(idEmpleado);
        if (e == null) throw new NegocioException("El empleado ya no existe.");
        e.setSalario(salario);
        e.setBono(bono);
        if (!empleadoDAO.actualizar(e)) throw new NegocioException("No se pudo guardar el salario y el bono.");
    }

    private static void exigirAdministrador(EmpleadoModel actor, String accion) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede " + accion + ".");
        }
    }

    /**
     * Alta de empleado desde la interfaz (solo ADMINISTRADOR): crea la cuenta de usuario y luego persona + empleado
     * (EmpleadoDAO.insertar los guarda en una transacción). Si el empleado falla se elimina la cuenta recién creada.
     */
    public EmpleadoModel registrarNuevo(EmpleadoModel actor, String dni, String primerNombre, String segundoNombre,
                                        String apellidoPaterno, String apellidoMaterno, String telefono, String correo,
                                        String usuario, String contrasena, String tipo, double salario,
                                        double bono) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede registrar empleados.");
        }
        if (!Validador.esDni(dni)) throw new NegocioException("DNI inválido (8 dígitos).");
        if (!Validador.esSoloLetras(primerNombre) || !Validador.esSoloLetrasOpcional(segundoNombre)
                || !Validador.esSoloLetras(apellidoPaterno) || !Validador.esSoloLetrasOpcional(apellidoMaterno)) {
            throw new NegocioException("Nombres y apellidos solo deben contener letras.");
        }
        telefono = Validador.noVacio(telefono) ? telefono.trim() : null;
        correo = Validador.noVacio(correo) ? correo.trim() : null;
        if (!Validador.esTelefonoOpcional(telefono) || !Validador.esCorreoOpcional(correo)) {
            throw new NegocioException("Teléfono (9 dígitos) o correo con formato inválido.");
        }
        if (!Validador.noVacio(usuario) || usuario.trim().length() < 4 || usuario.trim().length() > 30 || usuario.trim().contains(" ")) {
            throw new NegocioException("El usuario debe tener entre 4 y 30 caracteres, sin espacios.");
        }
        if (contrasena == null || contrasena.length() < 6) throw new NegocioException("La contraseña debe tener al menos 6 caracteres.");
        if (!Validador.estaEn(tipo, Validador.TIPOS_EMPLEADO)) throw new NegocioException("Rol no válido.");
        if (!Validador.esPositivo(salario) || !Validador.esNoNegativo(bono)) {
            throw new NegocioException("Salario mayor que 0 y bono no negativo.");
        }
        List<UsuarioModel> cuentas = usuarioDAO.listarTodos();
        for (UsuarioModel u : cuentas == null ? new ArrayList<UsuarioModel>() : cuentas) {
            if (u.getUsuario().equalsIgnoreCase(usuario.trim())) throw new NegocioException("Ese nombre de usuario ya existe.");
        }
        List<EmpleadoModel> empleados = empleadoDAO.listarTodos();
        for (EmpleadoModel e : empleados == null ? new ArrayList<EmpleadoModel>() : empleados) {
            if (dni.trim().equals(e.getDni())) throw new NegocioException("Ese DNI ya pertenece al empleado " + e.getNombreCompleto() + ".");
            if (telefono != null && telefono.equals(e.getTelefono())) throw new NegocioException("Ese teléfono ya pertenece a otro empleado.");
            if (correo != null && correo.equalsIgnoreCase(e.getCorreo())) throw new NegocioException("Ese correo ya pertenece a otro empleado.");
        }
        String idPersona = personaDAO.siguienteIdPersona();
        String idEmpleado = empleadoDAO.siguienteIdEmpleado();
        if (idPersona == null || idEmpleado == null) throw new NegocioException("No se pudo generar el código del empleado.");

        if (!usuarioDAO.insertar(new UsuarioModel(0, usuario.trim(), contrasena, "S"))) {
            throw new NegocioException("No se pudo crear la cuenta de usuario.");
        }
        int idUsuario = 0;
        for (UsuarioModel u : usuarioDAO.listarTodos()) {
            if (u.getUsuario().equalsIgnoreCase(usuario.trim())) idUsuario = u.getIdUsuario();
        }
        EmpleadoModel nuevo = new EmpleadoModel(idPersona, dni.trim(), primerNombre.trim(),
                Validador.noVacio(segundoNombre) ? segundoNombre.trim() : null, apellidoPaterno.trim(),
                Validador.noVacio(apellidoMaterno) ? apellidoMaterno.trim() : null, null, null, null, telefono, correo,
                idEmpleado, idUsuario, tipo.trim().toUpperCase(), salario, bono, LocalDate.now(), null, "ACTIVO", null);
        if (idUsuario == 0 || !empleadoDAO.insertar(nuevo)) {
            if (idUsuario != 0) usuarioDAO.eliminar(idUsuario);   // compensación: no dejar una cuenta huérfana
            throw new NegocioException("No se pudo registrar el empleado. Revisa que el DNI, teléfono y correo no estén repetidos.");
        }
        return nuevo;
    }
}
