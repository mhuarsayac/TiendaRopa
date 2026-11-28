package controllers;

import dao.VarianteProductoDAO;
import dao.impl.VarianteProductoDAOImpl;
import models.ProductoVentaModel;
import models.VarianteProductoModel;

public class VarianteProductoController {
    private final VarianteProductoDAO varianteProductoDAO = new VarianteProductoDAOImpl();

    public void registrar(int idVariante, int idProducto, String talla, String color, int stock) {
        VarianteProductoModel p = new VarianteProductoModel(idVariante, idProducto, talla, color, stock);
        if (varianteProductoDAO.insertar(p)) {
            System.out.println("Variante registrado.");
        } else {
            System.out.println("No se pudo registrar la variante.");
        }
    }

    public void mostrarTodos() {
        for (VarianteProductoModel c : varianteProductoDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarVariantePorCodigo(int idVariante) {
        VarianteProductoModel varianteBuscado = varianteProductoDAO.buscarPorCodigo(idVariante);
        if (varianteBuscado != null) {
            varianteBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar la variante");
        }
    }

    public void actualizarVariante(int idVariante, String talla, String color, int stock) {
        VarianteProductoModel varianteActualizable = varianteProductoDAO.buscarPorCodigo(idVariante);
        if (varianteActualizable != null) {
            System.out.println("La variante fue encontrado");
            varianteActualizable.setTalla(talla);
            varianteActualizable.setColor(color);
            varianteActualizable.setStock(stock);
            if (varianteProductoDAO.actualizar(varianteActualizable)) {
                System.out.println("La variante fue actualizado");
            } else {
                System.out.println("La variante no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar la variante");
        }
    }

    public void eliminarVariante(int idVariante) {
        if (varianteProductoDAO.eliminar(idVariante)) {
            System.out.println("Se elimino la variante");
        } else {
            System.out.println("No se elimino la variante");
        }
    }

    public ProductoVentaModel buscarParaVenta(int idVariante) {
        return varianteProductoDAO.buscarParaVenta(idVariante);
    }

    public boolean descontarStock(int idVariante, int cantidad) {
        return varianteProductoDAO.descontarStock(idVariante, cantidad);
    }
}
