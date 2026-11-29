package controllers;

import dao.EmpleadoDAO;
import dao.impl.EmpleadoDAOImpl;
import models.EmpleadoModel;
import utils.Validador;

import java.time.LocalDate;
import java.util.List;

public class EmpleadoController {

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();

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
}
