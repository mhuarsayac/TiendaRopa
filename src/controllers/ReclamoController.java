package controllers;

import dao.ReclamoDAO;
import dao.impl.ReclamoDAOImpl;
import models.ReclamoModel;
import utils.Validador;

public class ReclamoController {
    private final ReclamoDAO reclamoDAO = new ReclamoDAOImpl();

    public void registrar(int idReclamo, String idCliente, int idVenta, String idEmpleadoRegistro,
                          String idEmpleadoResolucion, String tipo, String descripcion,
                          String fechaRegistro, String estado, String respuesta,
                          String fechaResolucion) {
        if (!Validador.esIdCliente(idCliente) || !Validador.esIdEmpleado(idEmpleadoRegistro)
                || !Validador.esTipoReclamoValido(tipo) || !Validador.noVacio(descripcion)
                || !Validador.noVacio(fechaRegistro)
                || !Validador.esCoherenteEstadoReclamo(estado, idEmpleadoResolucion, respuesta, fechaResolucion)) {
            System.out.println("Datos de reclamo inválidos (verifique IDs, tipo, estado y que RESUELTO/RECHAZADO tengan respuesta y fecha de resolución).");
            return;
        }
        ReclamoModel p = new ReclamoModel(idReclamo, idCliente.trim(), idVenta, idEmpleadoRegistro.trim(),
                (idEmpleadoResolucion == null || idEmpleadoResolucion.isBlank()) ? null : idEmpleadoResolucion.trim(),
                tipo.trim().toUpperCase(), descripcion.trim(), fechaRegistro.trim(), estado.trim().toUpperCase(),
                (respuesta == null || respuesta.isBlank()) ? null : respuesta.trim(),
                (fechaResolucion == null || fechaResolucion.isBlank()) ? null : fechaResolucion.trim());
        if (reclamoDAO.insertar(p)) {
            System.out.println("Reclamo registrado.");
        } else {
            System.out.println("No se pudo registrar el reclamo.");
        }
    }

    public void mostrarTodos() {
        for (ReclamoModel c : reclamoDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarReclamoPorCodigo(int idReclamo) {
        if (!Validador.esEnteroPositivo(idReclamo)) {
            System.out.println("ID de reclamo inválido.");
            return;
        }
        ReclamoModel reclamoBuscado = reclamoDAO.buscarPorCodigo(idReclamo);
        if (reclamoBuscado != null) {
            reclamoBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el reclamo");
        }
    }

    public void actualizarReclamo(int idReclamo, String tipo, String descripcion) {
        if (!Validador.esEnteroPositivo(idReclamo) || !Validador.esTipoReclamoValido(tipo) || !Validador.noVacio(descripcion)) {
            System.out.println("Datos de reclamo inválidos.");
            return;
        }
        ReclamoModel reclamoActualizable = reclamoDAO.buscarPorCodigo(idReclamo);
        if (reclamoActualizable != null) {
            System.out.println("El reclamo fue encontrado");
            reclamoActualizable.setTipo(tipo.trim().toUpperCase());
            reclamoActualizable.setDescripcion(descripcion.trim());
            if (reclamoDAO.actualizar(reclamoActualizable)) {
                System.out.println("El reclamo fue actualizado");
            } else {
                System.out.println("El reclamo no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el reclamo");
        }
    }

    public void actualizarReclamoCompleto(int idReclamo, String tipo, String descripcion, String estado,
                                          String idEmpleadoResolucion, String respuesta, String fechaResolucion) {
        if (!Validador.esEnteroPositivo(idReclamo) || !Validador.esTipoReclamoValido(tipo)
                || !Validador.noVacio(descripcion)
                || !Validador.esCoherenteEstadoReclamo(estado, idEmpleadoResolucion, respuesta, fechaResolucion)) {
            System.out.println("Datos de reclamo inválidos (si está RESUELTO o RECHAZADO requiere respuesta y fecha de resolución).");
            return;
        }
        ReclamoModel reclamoActualizable = reclamoDAO.buscarPorCodigo(idReclamo);
        if (reclamoActualizable != null) {
            System.out.println("El reclamo fue encontrado");
            reclamoActualizable.setTipo(tipo.trim().toUpperCase());
            reclamoActualizable.setDescripcion(descripcion.trim());
            reclamoActualizable.setEstado(estado.trim().toUpperCase());
            reclamoActualizable.setIdEmpleadoResolucion((idEmpleadoResolucion == null || idEmpleadoResolucion.isBlank()) ? null : idEmpleadoResolucion.trim());
            reclamoActualizable.setRespuesta((respuesta == null || respuesta.isBlank()) ? null : respuesta.trim());
            reclamoActualizable.setFechaResolucion((fechaResolucion == null || fechaResolucion.isBlank()) ? null : fechaResolucion.trim());
            if (reclamoDAO.actualizar(reclamoActualizable)) {
                System.out.println("El reclamo fue actualizado");
            } else {
                System.out.println("El reclamo no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el reclamo");
        }
    }

    public void eliminarReclamo(int idReclamo) {
        if (!Validador.esEnteroPositivo(idReclamo)) {
            System.out.println("ID de reclamo inválido.");
            return;
        }
        if (reclamoDAO.eliminar(idReclamo)) {
            System.out.println("Se elimino el reclamo");
        } else {
            System.out.println("No se elimino el reclamo");
        }
    }
}
