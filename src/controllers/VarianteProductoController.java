package controllers;

import java.util.List;
import dao.MovimientoStockDAO;
import dao.ProductoDAO;
import dao.VarianteProductoDAO;
import dao.impl.MovimientoStockDAOImpl;
import dao.impl.ProductoDAOImpl;
import dao.impl.VarianteProductoDAOImpl;
import models.EmpleadoModel;
import models.MovimientoStockModel;
import models.ProductoModel;
import models.ProductoVentaModel;
import models.VarianteProductoModel;
import services.DatabaseConnector;
import utils.Fechas;
import utils.NegocioException;
import utils.Validador;

import java.sql.Connection;
import java.sql.SQLException;

public class VarianteProductoController {
    private final VarianteProductoDAO varianteProductoDAO = new VarianteProductoDAOImpl();
    private final MovimientoStockDAO movimientoStockDAO = new MovimientoStockDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();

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

    /**
     * Subtotal de una línea aplicando el descuento por volumen del producto
     * (ProductoModel.calcularPrecioVenta). Si el producto no se encuentra, precio * cantidad.
     */
    public double calcularSubtotal(ProductoVentaModel pv, int cantidad) {
        ProductoModel producto = productoDAO.buscarPorCodigo(pv.getIdProducto());
        double subtotal = producto == null ? -1 : producto.calcularPrecioVenta(cantidad);
        return subtotal >= 0 ? subtotal : Math.round(pv.getPrecio() * cantidad * 100.0) / 100.0;
    }

    /**
     * Ajuste manual de inventario (solo ADMINISTRADOR). Stock y kardex se guardan en una transacción.
     * @param tipo "INGRESO" (suma la cantidad al stock) o "AJUSTE" (fija el stock en la cantidad indicada).
     */
    public void ajustarStock(EmpleadoModel actor, int idVariante, String tipo, int cantidad,
                             String observacion) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede ajustar el stock.");
        }
        VarianteProductoModel v = varianteProductoDAO.buscarPorCodigo(idVariante);
        if (v == null) throw new NegocioException("La variante ya no existe.");
        int anterior = v.getStock();
        int nuevo;
        int movimiento;
        if ("INGRESO".equals(tipo)) {
            if (cantidad <= 0) throw new NegocioException("La cantidad de ingreso debe ser mayor que 0.");
            nuevo = anterior + cantidad;
            movimiento = cantidad;
        } else if ("AJUSTE".equals(tipo)) {
            if (cantidad < 0) throw new NegocioException("El stock no puede ser negativo.");
            nuevo = cantidad;
            movimiento = Math.abs(nuevo - anterior);
            if (movimiento == 0) throw new NegocioException("El stock ya es " + anterior + ": no hay nada que ajustar.");
        } else {
            throw new NegocioException("Tipo de movimiento no válido.");
        }
        String obs = (observacion == null ? "" : observacion.trim());
        if ("AJUSTE".equals(tipo)) obs = "Ajuste " + anterior + " → " + nuevo + (obs.isEmpty() ? "" : ": " + obs);
        if (obs.length() > 200) obs = obs.substring(0, 200);

        try (Connection cn = DatabaseConnector.getConnection()) {
            if (cn == null) throw new NegocioException("No hay conexión con la base de datos.");
            cn.setAutoCommit(false);
            try {
                boolean ok = nuevo >= anterior
                        ? varianteProductoDAO.reponerStock(cn, idVariante, movimiento)
                        : varianteProductoDAO.descontarStock(cn, idVariante, movimiento);
                if (!ok) throw new NegocioException("No se pudo actualizar el stock.");
                int stockFinal = varianteProductoDAO.obtenerStock(cn, idVariante);
                if (!movimientoStockDAO.insertar(cn, new MovimientoStockModel(0, idVariante, 0, tipo, movimiento,
                        stockFinal, Fechas.ahora(), obs))) {
                    throw new NegocioException("No se pudo registrar el movimiento en el kardex.");
                }
                cn.commit();
            } catch (NegocioException e) {
                cn.rollback();
                throw e;
            } catch (RuntimeException e) {
                cn.rollback();
                throw new NegocioException("Error inesperado al ajustar el stock: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new NegocioException("Error con la conexión/transacción: " + e.getMessage());
        }
    }

    /** Alta de variante (talla/color/stock inicial) desde la interfaz. Solo ADMINISTRADOR; el stock inicial queda en el kardex. */
    public VarianteProductoModel crear(EmpleadoModel actor, int idProducto, String talla, String color,
                                       int stock) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede registrar variantes.");
        }
        if (productoDAO.buscarPorCodigo(idProducto) == null) throw new NegocioException("El producto ya no existe.");
        if (!Validador.esTallaValida(talla)) throw new NegocioException("Talla no válida (XS, S, M, L, XL, XXL o 20-49).");
        if (!Validador.noVacio(color)) throw new NegocioException("El color es obligatorio.");
        if (!Validador.esEnteroNoNegativo(stock)) throw new NegocioException("El stock inicial no puede ser negativo.");
        List<VarianteProductoModel> existentes = varianteProductoDAO.listarTodos();
        if (existentes != null) {
            for (VarianteProductoModel v : existentes) {
                if (v.getIdProducto() == idProducto && talla.trim().equalsIgnoreCase(v.getTalla())
                        && color.trim().equalsIgnoreCase(v.getColor())) {
                    throw new NegocioException("Esa talla y color ya existen para este producto: use \"Registrar ingreso\" para sumar stock.");
                }
            }
        }
        VarianteProductoModel v = new VarianteProductoModel(0, idProducto, talla.trim().toUpperCase(), color.trim(), stock);
        if (!varianteProductoDAO.insertar(v)) throw new NegocioException("No se pudo registrar la variante.");
        return v;
    }
}
