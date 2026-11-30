package controllers;

import dao.GeneroDAO;
import dao.impl.GeneroDAOImpl;
import models.GeneroModel;
import utils.Validador;

import java.util.ArrayList;
import java.util.List;

public class GeneroController {
    private final GeneroDAO generoDAO = new GeneroDAOImpl();

    public void registrar(int idGenero, String nombre) {
        if (!Validador.noVacio(nombre)) {
            System.out.println("El nombre del género no puede estar vacío.");
            return;
        }
        GeneroModel p = new GeneroModel(idGenero, nombre.trim());
        if (generoDAO.insertar(p)) {
            System.out.println("Genero registrado.");
        } else {
            System.out.println("No se pudo registrar el genero.");
        }
    }

    /** Para la interfaz gráfica (listas desplegables). */
    public List<GeneroModel> listar() {
        List<GeneroModel> lista = generoDAO.listarTodos();
        return lista == null ? new ArrayList<>() : lista;
    }

    public void mostrarTodos() {
        for (GeneroModel c : generoDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarGeneroPorCodigo(int documento) {
        if (!Validador.esEnteroPositivo(documento)) {
            System.out.println("ID de género inválido.");
            return;
        }
        GeneroModel generoBuscado = generoDAO.buscarPorCodigo(documento);
        if (generoBuscado != null) {
            generoBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el genero");
        }
    }

    public void actualizarGenero(int idGenero, String nombre) {
        if (!Validador.esEnteroPositivo(idGenero) || !Validador.noVacio(nombre)) {
            System.out.println("Datos de género inválidos.");
            return;
        }
        GeneroModel generoActualizable = generoDAO.buscarPorCodigo(idGenero);
        if (generoActualizable != null) {
            System.out.println("El genero fue encontrado");
            generoActualizable.setNombre(nombre.trim());
            if (generoDAO.actualizar(generoActualizable)) {
                System.out.println("El genero fue actualizado");
            } else {
                System.out.println("El genero no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el genero");
        }
    }

    public void eliminarGenero(int idGenero) {
        if (!Validador.esEnteroPositivo(idGenero)) {
            System.out.println("ID de género inválido.");
            return;
        }
        if (generoDAO.eliminar(idGenero)) {
            System.out.println("Se elimino el genero");
        } else {
            System.out.println("No se elimino el genero");
        }
    }
}
