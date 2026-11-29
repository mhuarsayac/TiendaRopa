package controllers;

import dao.ProductoDAO;
import dao.impl.ProductoDAOImpl;
import models.CrearProducto;
import models.ProductoModel;
import models.ReporteDesempenoProductoModel;
import utils.Validador;

import java.util.List;

public class ProductoController {
    private final ProductoDAO productoDAO = new ProductoDAOImpl();

    public void registrar(int idProducto, String codigo, String nombre, String descripcion,
                          double precio, int idGenero, int idCategoria, String activo) {
        if (!Validador.noVacio(codigo) || !Validador.noVacio(nombre) || !Validador.esPositivo(precio)
                || !Validador.esEnteroPositivo(idGenero) || !Validador.esEnteroPositivo(idCategoria)
                || !Validador.esEstadoActivoValido(activo)) {
            System.out.println("Datos de producto inválidos.");
            return;
        }
        String activoDB = Validador.normalizarActivoDB(activo);
        ProductoModel p = CrearProducto.crear(idProducto, codigo.trim(), nombre.trim(),
                descripcion == null ? null : descripcion.trim(), precio, idGenero, idCategoria, activoDB);
        if (p == null) {
            System.out.println("Categoría de producto no válida.");
            return;
        }
        if (productoDAO.insertar(p)) {
            System.out.println("Producto registrado.");
        } else {
            System.out.println("No se pudo registrar el Producto.");
        }
    }

    public void mostrarTodos() {
        for (ProductoModel c : productoDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarProductoPorId(int idProducto) {
        if (!Validador.esEnteroPositivo(idProducto)) {
            System.out.println("ID de producto inválido.");
            return;
        }
        ProductoModel productoBuscado = productoDAO.buscarPorCodigo(idProducto);
        if (productoBuscado != null) {
            productoBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el producto");
        }
    }

    public void actualizarProducto(int idProducto, String nombre, String descripcion, double precio) {
        if (!Validador.esEnteroPositivo(idProducto) || !Validador.noVacio(nombre) || !Validador.esPositivo(precio)) {
            System.out.println("Datos de producto inválidos.");
            return;
        }
        ProductoModel productoActualizable = productoDAO.buscarPorCodigo(idProducto);
        if (productoActualizable != null) {
            System.out.println("El producto fue encontrado");
            productoActualizable.setNombre(nombre.trim());
            productoActualizable.setDescripcion(descripcion == null ? null : descripcion.trim());
            productoActualizable.setPrecio(precio);
            if (productoDAO.actualizar(productoActualizable)) {
                System.out.println("El producto fue actualizado");
            } else {
                System.out.println("El producto no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el producto");
        }
    }

    public void actualizarProducto(int idProducto, String nombre, String descripcion, double precio, String activo) {
        if (!Validador.esEnteroPositivo(idProducto) || !Validador.noVacio(nombre) || !Validador.esPositivo(precio)
                || !Validador.esEstadoActivoValido(activo)) {
            System.out.println("Datos de producto inválidos.");
            return;
        }
        ProductoModel productoActualizable = productoDAO.buscarPorCodigo(idProducto);
        if (productoActualizable != null) {
            System.out.println("El producto fue encontrado");
            productoActualizable.setNombre(nombre.trim());
            productoActualizable.setDescripcion(descripcion == null ? null : descripcion.trim());
            productoActualizable.setPrecio(precio);
            productoActualizable.setActivo(Validador.normalizarActivoDB(activo));
            if (productoDAO.actualizar(productoActualizable)) {
                System.out.println("El producto fue actualizado");
            } else {
                System.out.println("El producto no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el producto");
        }
    }

    public void eliminarProducto(int idProducto) {
        if (!Validador.esEnteroPositivo(idProducto)) {
            System.out.println("ID de producto inválido.");
            return;
        }
        if (productoDAO.eliminar(idProducto)) {
            System.out.println("Se elimino el producto");
        } else {
            System.out.println("No se elimino el producto");
        }
    }

    public void consultarReporteDesempeno(Integer idCategoria) {
        if (idCategoria != null && idCategoria < 0) {
            System.out.println("ID de categoría inválido.");
            return;
        }
        List<ReporteDesempenoProductoModel> reporte = productoDAO.consultarReporteDesempeno(idCategoria);
        if (reporte.isEmpty()) {
            System.out.println("No hay datos de desempeño de productos para mostrar.");
        } else {
            for (ReporteDesempenoProductoModel r : reporte) {
                r.mostrarInformacion();
            }
        }
    }
}
