package controllers;

import dao.VarianteProductoDAO;
import dao.impl.VarianteProductoDAOImpl;
import models.ProductoVentaModel;
import models.VarianteProductoModel;
import utils.Validador;

public class VarianteProductoController {
    private final VarianteProductoDAO varianteProductoDAO = new VarianteProductoDAOImpl();

    public void registrar(int idVariante, int idProducto, String talla, String color, int stock) {
        if (!Validador.esEnteroPositivo(idProducto) || !Validador.esTallaValida(talla)
                || !Validador.noVacio(color) || !Validador.esEnteroNoNegativo(stock)) {
            System.out.println("Datos de variante inválidos (verifique talla XS/S/M/L/XL/XXL/20-49 y stock >= 0).");
            return;
        }
        VarianteProductoModel p = new VarianteProductoModel(idVariante, idProducto, talla.trim().toUpperCase(), color.trim(), stock);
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
        if (!Validador.esEnteroPositivo(idVariante)) {
            System.out.println("ID de variante inválido.");
            return;
        }
        VarianteProductoModel varianteBuscado = varianteProductoDAO.buscarPorCodigo(idVariante);
        if (varianteBuscado != null) {
            varianteBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar la variante");
        }
    }

    public void actualizarVariante(int idVariante, String talla, String color, int stock) {
        if (!Validador.esEnteroPositivo(idVariante) || !Validador.esTallaValida(talla)
                || !Validador.noVacio(color) || !Validador.esEnteroNoNegativo(stock)) {
            System.out.println("Datos de variante inválidos.");
            return;
        }
        VarianteProductoModel varianteActualizable = varianteProductoDAO.buscarPorCodigo(idVariante);
        if (varianteActualizable != null) {
            System.out.println("La variante fue encontrado");
            varianteActualizable.setTalla(talla.trim().toUpperCase());
            varianteActualizable.setColor(color.trim());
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
        if (!Validador.esEnteroPositivo(idVariante)) {
            System.out.println("ID de variante inválido.");
            return;
        }
        if (varianteProductoDAO.eliminar(idVariante)) {
            System.out.println("Se elimino la variante");
        } else {
            System.out.println("No se elimino la variante");
        }
    }

    public ProductoVentaModel buscarParaVenta(int idVariante) {
        if (!Validador.esEnteroPositivo(idVariante)) {
            return null;
        }
        return varianteProductoDAO.buscarParaVenta(idVariante);
    }

    public boolean descontarStock(int idVariante, int cantidad) {
        if (!Validador.esEnteroPositivo(idVariante) || !Validador.esEnteroPositivo(cantidad)) {
            return false;
        }
        return varianteProductoDAO.descontarStock(idVariante, cantidad);
    }
}
