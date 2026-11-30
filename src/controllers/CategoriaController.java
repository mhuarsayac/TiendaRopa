package controllers;

import dao.CategoriaDAO;
import dao.impl.CategoriaDAOImpl;
import models.CategoriaModel;
import utils.Validador;

import java.util.ArrayList;
import java.util.List;

public class CategoriaController {
    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();

    public void registrar(int idCategoria, String nombre) {
        if (!Validador.noVacio(nombre)) {
            System.out.println("El nombre de la categoría no puede estar vacío.");
            return;
        }
        CategoriaModel p = new CategoriaModel(idCategoria, nombre.trim());
        if (categoriaDAO.insertar(p)) {
            System.out.println("Categoria registrado.");
        } else {
            System.out.println("No se pudo registrar la categoria.");
        }
    }

    /** Para la interfaz gráfica (listas desplegables). */
    public List<CategoriaModel> listar() {
        List<CategoriaModel> lista = categoriaDAO.listarTodos();
        return lista == null ? new ArrayList<>() : lista;
    }

    public void mostrarTodos() {
        for (CategoriaModel c : categoriaDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarCategoriaPorCodigo(int documento) {
        if (!Validador.esEnteroPositivo(documento)) {
            System.out.println("ID de categoría inválido.");
            return;
        }
        CategoriaModel categoriaBuscado = categoriaDAO.buscarPorCodigo(documento);
        if (categoriaBuscado != null) {
            categoriaBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar la categoria");
        }
    }

    public void actualizarCategoria(int idCategoria, String nombre) {
        if (!Validador.esEnteroPositivo(idCategoria) || !Validador.noVacio(nombre)) {
            System.out.println("Datos de categoría inválidos.");
            return;
        }
        CategoriaModel categoriaActualizable = categoriaDAO.buscarPorCodigo(idCategoria);
        if (categoriaActualizable != null) {
            System.out.println("La categoria fue encontrado");
            categoriaActualizable.setNombre(nombre.trim());
            if (categoriaDAO.actualizar(categoriaActualizable)) {
                System.out.println("La categoria fue actualizado");
            } else {
                System.out.println("La categoria no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar la categoria");
        }
    }

    public void eliminarCategoria(int idCategoria) {
        if (!Validador.esEnteroPositivo(idCategoria)) {
            System.out.println("ID de categoría inválido.");
            return;
        }
        if (categoriaDAO.eliminar(idCategoria)) {
            System.out.println("Se elimino la categoria");
        } else {
            System.out.println("No se elimino la categoria");
        }
    }
}
