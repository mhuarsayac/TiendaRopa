package controllers;

import dao.ClienteDAO;
import dao.impl.ClienteDAOImpl;
import models.ClienteModel;
import utils.Validador;

import java.time.LocalDate;
import java.util.List;

public class ClienteController {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    private boolean validarDatosCliente(String idPersona, String dni, String primerNombre,
                                        String segundoNombre, String apellidoPaterno, String apellidoMaterno,
                                        String codigoPostal, String telefono, String correo,
                                        String idCliente, String idNivelCliente, LocalDate fechaRegistro) {
        if (!Validador.esIdPersona(idPersona) || !Validador.esIdCliente(idCliente)) {
            System.out.println("Formato de ID inválido (use PER-0001 y CLI-0001).");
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
        if (!Validador.noVacio(idNivelCliente) || !idNivelCliente.trim().matches("\\d+") || !Validador.esFechaNoFutura(fechaRegistro)) {
            System.out.println("Nivel de cliente o fecha de registro inválidos.");
            return false;
        }
        return true;
    }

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
}
