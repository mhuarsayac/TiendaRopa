package controllers;

import utils.NegocioException;
import models.EmpleadoModel;
import dao.CategoriaDAO;
import dao.GeneroDAO;
import dao.ProductoDAO;
import dao.VarianteProductoDAO;
import dao.impl.CategoriaDAOImpl;
import dao.impl.GeneroDAOImpl;
import dao.impl.ProductoDAOImpl;
import dao.impl.VarianteProductoDAOImpl;
import models.CategoriaModel;
import models.CrearProducto;
import models.GeneroModel;
import models.ItemCatalogo;
import models.ProductoModel;
import models.ReporteDesempenoProductoModel;
import models.VarianteProductoModel;
import utils.Validador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProductoController {
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final VarianteProductoDAO varianteDAO = new VarianteProductoDAOImpl();
    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();
    private final GeneroDAO generoDAO = new GeneroDAOImpl();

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

    /**
     * Catálogo para la UI: una fila por variante (talla + color + stock) con los datos de su producto.
     * El administrador también ve los productos recién creados que aún no tienen variante, para poder
     * seleccionarlos y darles una talla/color; el vendedor solo ve variantes con las que se puede vender.
     * @param soloActivos true para el vendedor (oculta productos inactivos); false para el administrador.
     */
    public List<ItemCatalogo> listarCatalogo(boolean soloActivos) {
        Map<Integer, ProductoModel> productos = new HashMap<>();
        for (ProductoModel p : nn(productoDAO.listarTodos())) {
            if (p != null) productos.put(p.getIdProducto(), p);
        }
        Map<Integer, String> categorias = new HashMap<>();
        for (CategoriaModel c : nn(categoriaDAO.listarTodos())) categorias.put(c.getIdCategoria(), c.getNombre());
        Map<Integer, String> generos = new HashMap<>();
        for (GeneroModel g : nn(generoDAO.listarTodos())) generos.put(g.getIdGenero(), g.getNombre());

        List<ItemCatalogo> items = new ArrayList<>();
        Set<Integer> conVariante = new HashSet<>();
        for (VarianteProductoModel v : nn(varianteDAO.listarTodos())) {
            ProductoModel p = productos.get(v.getIdProducto());
            if (p == null) continue;
            conVariante.add(p.getIdProducto());
            if (soloActivos && !Validador.esActivo(p.getActivo())) continue;
            items.add(new ItemCatalogo(v.getIdVariante(), p, v.getTalla(), v.getColor(), v.getStock(),
                    categorias.getOrDefault(p.getIdCategoria(), "—"),
                    generos.getOrDefault(p.getIdGenero(), "—")));
        }
        if (!soloActivos) {
            for (ProductoModel p : productos.values()) {
                if (conVariante.contains(p.getIdProducto())) continue;
                items.add(new ItemCatalogo(0, p, "—", "—", 0,
                        categorias.getOrDefault(p.getIdCategoria(), "—"),
                        generos.getOrDefault(p.getIdGenero(), "—")));
            }
        }
        items.sort(Comparator.comparing(ItemCatalogo::getNombre, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ItemCatalogo::getTalla)
                .thenComparing(ItemCatalogo::getColor));
        return items;
    }

    private static <T> List<T> nn(List<T> l) {
        return l == null ? new ArrayList<T>() : l;
    }

    private static void exigirAdmin(EmpleadoModel actor, String accion) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede " + accion + ".");
        }
    }

    /** Alta de producto desde la interfaz (solo ADMINISTRADOR). El id lo genera la base de datos. */
    public ProductoModel crear(EmpleadoModel actor, String codigo, String nombre, String descripcion, double precio,
                               int idGenero, int idCategoria) throws NegocioException {
        exigirAdmin(actor, "registrar productos");
        if (!Validador.noVacio(codigo) || codigo.trim().length() > 20) throw new NegocioException("Código obligatorio (máx. 20 caracteres).");
        if (!Validador.noVacio(nombre)) throw new NegocioException("El nombre es obligatorio.");
        if (!Validador.esPositivo(precio)) throw new NegocioException("El precio debe ser mayor que 0.");
        if (!Validador.esEnteroPositivo(idGenero) || !Validador.esEnteroPositivo(idCategoria)) {
            throw new NegocioException("Elige la categoría y el género.");
        }
        List<ProductoModel> existentes = productoDAO.listarTodos();
        if (existentes != null) {
            for (ProductoModel e : existentes) {
                if (codigo.trim().equalsIgnoreCase(e.getCodigo())) throw new NegocioException("Ya existe un producto con el código " + e.getCodigo() + ".");
            }
        }
        ProductoModel p = CrearProducto.crear(0, codigo.trim(), nombre.trim(),
                Validador.noVacio(descripcion) ? descripcion.trim() : null, precio, idGenero, idCategoria, "S");
        if (p == null || !productoDAO.insertar(p)) throw new NegocioException("No se pudo registrar el producto.");
        return p;
    }

    /** Edición de producto desde la interfaz (solo ADMINISTRADOR). activo: true = visible para el vendedor. */
    public void editar(EmpleadoModel actor, int idProducto, String nombre, String descripcion, double precio,
                       boolean activo) throws NegocioException {
        exigirAdmin(actor, "editar productos");
        if (!Validador.noVacio(nombre)) throw new NegocioException("El nombre es obligatorio.");
        if (!Validador.esPositivo(precio)) throw new NegocioException("El precio debe ser mayor que 0.");
        ProductoModel p = productoDAO.buscarPorCodigo(idProducto);
        if (p == null) throw new NegocioException("El producto ya no existe.");
        p.setNombre(nombre.trim());
        p.setDescripcion(Validador.noVacio(descripcion) ? descripcion.trim() : null);
        p.setPrecio(precio);
        p.setActivo(activo ? "S" : "N");
        if (!productoDAO.actualizar(p)) throw new NegocioException("No se pudo actualizar el producto.");
    }
}
