package controllers;

import dao.ReclamoDAO;
import dao.impl.ReclamoDAOImpl;
import models.EmpleadoModel;
import models.ReclamoModel;
import utils.Fechas;
import utils.NegocioException;
import utils.Validador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    /** Lista de reclamos (más recientes primero) para la UI. */
    public List<ReclamoModel> listar() {
        List<ReclamoModel> l = reclamoDAO.listarTodos();
        l = l == null ? new ArrayList<ReclamoModel>() : new ArrayList<>(l);
        l.sort(Comparator.comparingInt(ReclamoModel::getIdReclamo).reversed());
        return l;
    }

    /** Administrador: todos los reclamos. Vendedor: solo los que él registró (el filtro lo impone el Controller). */
    public List<ReclamoModel> listarPara(EmpleadoModel actor) throws NegocioException {
        if (actor == null) throw new NegocioException("No hay un usuario en sesión.");
        List<ReclamoModel> todos = listar();
        if (Validador.esAdministrador(actor.getTipo())) return todos;
        List<ReclamoModel> propios = new ArrayList<>();
        for (ReclamoModel r : todos) {
            if (actor.getIdEmpleado().equals(r.getIdEmpleadoRegistro())) propios.add(r);
        }
        return propios;
    }

    /** Registra un reclamo nuevo (PENDIENTE). Pueden hacerlo VENDEDOR y ADMINISTRADOR. idVenta <= 0 = sin venta asociada. */
    public ReclamoModel registrarNuevo(EmpleadoModel actor, String idCliente, int idVenta, String tipo,
                                       String descripcion) throws NegocioException {
        if (actor == null) throw new NegocioException("No hay un usuario en sesión.");
        if (!Validador.esIdCliente(idCliente)) throw new NegocioException("Indica el código del cliente (formato CLI-0001).");
        if (!Validador.esTipoReclamoValido(tipo)) throw new NegocioException("Elige un tipo de reclamo válido.");
        if (!Validador.noVacio(descripcion)) throw new NegocioException("Describe el reclamo.");
        if (descripcion.trim().length() > 500) throw new NegocioException("La descripción no puede superar 500 caracteres.");
        ReclamoModel r = new ReclamoModel(0, idCliente.trim(), idVenta, actor.getIdEmpleado(), null,
                tipo.trim().toUpperCase(), descripcion.trim(), Fechas.ahora(), "PENDIENTE", null, null);
        if (!reclamoDAO.insertar(r)) {
            throw new NegocioException("No se pudo registrar el reclamo. Verifica que el cliente y la venta existan.");
        }
        return r;
    }

    /** Solo el ADMINISTRADOR resuelve reclamos (estado EN_PROCESO, RESUELTO o RECHAZADO + respuesta). */
    public void resolver(EmpleadoModel actor, int idReclamo, String estado, String respuesta) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede responder o cambiar el estado de un reclamo.");
        }
        ReclamoModel r = reclamoDAO.buscarPorCodigo(idReclamo);
        if (r == null) throw new NegocioException("El reclamo ya no existe.");
        boolean cierra = "RESUELTO".equalsIgnoreCase(estado) || "RECHAZADO".equalsIgnoreCase(estado);
        if (!Validador.esEstadoReclamoValido(estado)) throw new NegocioException("Estado no válido.");
        if (cierra && !Validador.noVacio(respuesta)) throw new NegocioException("Para resolver o rechazar escribe la respuesta al cliente.");
        r.setEstado(estado.trim().toUpperCase());
        r.setRespuesta(Validador.noVacio(respuesta) ? respuesta.trim() : null);
        r.setIdEmpleadoResolucion(cierra ? actor.getIdEmpleado() : null);
        r.setFechaResolucion(cierra ? Fechas.ahora() : null);
        if (!reclamoDAO.actualizar(r)) throw new NegocioException("No se pudo actualizar el reclamo.");
    }
}
