package controllers;

import dao.NivelClienteDAO;
import dao.impl.NivelClienteDAOImpl;
import models.NivelClienteModel;
import utils.Validador;

import java.util.ArrayList;
import java.util.List;

public class NivelClienteController {
    private final NivelClienteDAO nivelClienteDAO = new NivelClienteDAOImpl();

    public void registrar(int idNivelCliente, String nombre, double montoMinimo) {
        if (!Validador.noVacio(nombre) || !Validador.esNoNegativo(montoMinimo)) {
            System.out.println("Datos de nivel de cliente inválidos.");
            return;
        }
        NivelClienteModel p = new NivelClienteModel(idNivelCliente, nombre.trim(), montoMinimo);
        if (nivelClienteDAO.insertar(p)) {
            System.out.println("Nivel de cliente registrado.");
        } else {
            System.out.println("No se pudo registrar el nivel de cliente.");
        }
    }

    /** Para la interfaz gráfica (listas desplegables). */
    public List<NivelClienteModel> listar() {
        List<NivelClienteModel> lista = nivelClienteDAO.listarTodos();
        return lista == null ? new ArrayList<>() : lista;
    }

    public void mostrarTodos() {
        for (NivelClienteModel c : nivelClienteDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarNivelPorCodigo(int documento) {
        if (!Validador.esEnteroPositivo(documento)) {
            System.out.println("ID de nivel inválido.");
            return;
        }
        NivelClienteModel nivelBuscado = nivelClienteDAO.buscarPorCodigo(documento);
        if (nivelBuscado != null) {
            nivelBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el nivel");
        }
    }

    public void actualizarNivel(int idNivelCliente, String nombre, double montoMinimo) {
        if (!Validador.esEnteroPositivo(idNivelCliente) || !Validador.noVacio(nombre) || !Validador.esNoNegativo(montoMinimo)) {
            System.out.println("Datos de nivel inválidos.");
            return;
        }
        NivelClienteModel nivelActualizable = nivelClienteDAO.buscarPorCodigo(idNivelCliente);
        if (nivelActualizable != null) {
            System.out.println("El nivel fue encontrado");
            nivelActualizable.setNombre(nombre.trim());
            nivelActualizable.setMontoMinimo(montoMinimo);
            if (nivelClienteDAO.actualizar(nivelActualizable)) {
                System.out.println("El nivel fue actualizado");
            } else {
                System.out.println("El nivel no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el nivel");
        }
    }

    public void eliminarNivel(int idNivelCliente) {
        if (!Validador.esEnteroPositivo(idNivelCliente)) {
            System.out.println("ID de nivel inválido.");
            return;
        }
        if (nivelClienteDAO.eliminar(idNivelCliente)) {
            System.out.println("Se elimino el nivel");
        } else {
            System.out.println("No se elimino el nivel");
        }
    }

    public void eliminarCliente(int idNivelCliente) {
        eliminarNivel(idNivelCliente);
    }
}
