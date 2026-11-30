package ui;

import controllers.CategoriaController;
import controllers.ClienteController;
import controllers.EmpleadoController;
import controllers.GeneroController;
import controllers.LoginController;
import controllers.MovimientoStockController;
import controllers.ProductoController;
import controllers.ReclamoController;
import controllers.ReportController;
import controllers.VarianteProductoController;
import controllers.VentaController;

/**
 * Punto único donde la interfaz gráfica obtiene los Controllers (View -> Controller -> DAO).
 * Las vistas no hablan con DAOs ni con la base de datos.
 */
public class Controladores {
    public final LoginController login = new LoginController();
    public final ClienteController clientes = new ClienteController();
    public final VentaController ventas = new VentaController();
    public final EmpleadoController empleados = new EmpleadoController();
    public final ProductoController productos = new ProductoController();
    public final VarianteProductoController variantes = new VarianteProductoController();
    public final MovimientoStockController movimientos = new MovimientoStockController();
    public final ReclamoController reclamos = new ReclamoController();
    public final ReportController reportes = new ReportController();
    public final CategoriaController categorias = new CategoriaController();
    public final GeneroController generos = new GeneroController();
}
