package controllers;

import dao.*;
import dao.impl.*;
import models.BonoModel;
import models.Boleta;
import models.ClienteModel;
import models.DetalleVentaModel;
import models.EmpleadoModel;
import models.LineaCarrito;
import models.MovimientoStockModel;
import models.PagoModel;
import models.ProductoModel;
import models.ProductoVentaModel;
import models.VarianteProductoModel;
import models.VentaModel;
import services.AuditoriaService;
import services.DatabaseConnector;
import utils.Fechas;
import utils.NegocioException;
import utils.Validador;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VentaController {
    private final VentaDAO ventaDAO = new VentaDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();
    private final DetalleVentaDAO detalleVentaDAO = new DetalleVentaDAOImpl();
    private final VarianteProductoDAO varianteProductoDAO = new VarianteProductoDAOImpl();
    private final PagoDAO pagoDAO = new PagoDAOImpl();
    private final MovimientoStockDAO movimientoStockDAO = new MovimientoStockDAOImpl();

    public int registrar(String idEmpleado, String idCliente, String fechaHora,
                         double total, String estado) {
        if (!Validador.esIdEmpleado(idEmpleado) || !Validador.esIdCliente(idCliente)
                || !Validador.noVacio(fechaHora) || !Validador.esPositivo(total)
                || !Validador.estaEn(estado, Validador.ESTADOS)) {
            System.out.println("Datos de venta inválidos.");
            return -1;
        }
        if (!productoDAO.existenProductosDisponibles()) {
            System.out.println("No hay productos disponibles para realizar la venta");
            return -1;
        }

        // verifica que exista el cliente en el sistema para poder registrar su venta
        if (clienteDAO.buscarPorCodigo(idCliente) == null) {
            System.out.println("No existe un cliente con ese codigo");
            return -1;
        }

        VentaModel p = new VentaModel(0, idEmpleado, idCliente, fechaHora, total, estado.trim().toUpperCase());
        int idVentaGenerado = ventaDAO.insertarYObtenerId(p);

        if (idVentaGenerado != -1) {
            System.out.println("Venta registrada correctamente.");
            System.out.println("ID de venta generado: " + idVentaGenerado);
            return idVentaGenerado;
        }

        System.out.println("No se pudo registrar la venta.");
        return -1;
    }

    public void mostrarTodos() {
        for (VentaModel c : ventaDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarVentaPorCodigo(int documento) {
        if (!Validador.esEnteroPositivo(documento)) {
            System.out.println("ID de venta inválido.");
            return;
        }
        VentaModel ventaBuscado = ventaDAO.buscarPorCodigo(documento);
        if (ventaBuscado != null) {
            ventaBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar la venta");
        }
    }

    /**
     * Modificar una venta ya registrada es una operación reservada al ADMINISTRADOR.
     * La regla vive aquí (y no en la vista) para que ocultar un botón no sea la única barrera.
     */
    public void actualizarVenta(EmpleadoModel actor, int idVenta, double total, String estado) {
        try {
            exigirAdministrador(actor, "actualizar ventas");
        } catch (NegocioException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (!Validador.esEnteroPositivo(idVenta) || !Validador.esNoNegativo(total)
                || !Validador.estaEn(estado, Validador.ESTADOS)) {
            System.out.println("Datos de venta inválidos.");
            return;
        }
        VentaModel ventaActualizable = ventaDAO.buscarPorCodigo(idVenta);
        if (ventaActualizable != null) {
            System.out.println("La venta fue encontrado");
            ventaActualizable.setTotal(total);
            ventaActualizable.setEstado(estado.trim().toUpperCase());
            if (ventaDAO.actualizar(ventaActualizable)) {
                System.out.println("La venta fue actualizado");
            } else {
                System.out.println("La venta no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar la venta");
        }
    }

    public void eliminarVenta(EmpleadoModel actor, int idVenta) {
        try {
            exigirAdministrador(actor, "eliminar ventas");
        } catch (NegocioException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (!Validador.esEnteroPositivo(idVenta)) {
            System.out.println("ID de venta inválido.");
            return;
        }
        if (ventaDAO.eliminar(idVenta)) {
            System.out.println("Se elimino la venta");
        } else {
            System.out.println("No se elimino la venta");
        }
    }

    public void mostrarTodosEmpleado(String idEmpleado) {
        if (!Validador.esIdEmpleado(idEmpleado)) {
            System.out.println("ID de empleado inválido (formato EMP-0001).");
            return;
        }
        for (VentaModel c : ventaDAO.listarVentasPorIdEmpleado(idEmpleado)) {
            c.mostrarInformacion();
        }
    }

    public void consultarBonos(String idEmpleado, int anio, int mes) {
        try {
            for (BonoModel b : obtenerBonos(idEmpleado, anio, mes)) {
                b.mostrarInformacion();
            }
        } catch (NegocioException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Bonos del mes (sp_consultar_bonos); idEmpleado null = todos los vendedores. */
    public List<BonoModel> obtenerBonos(String idEmpleado, int anio, int mes) throws NegocioException {
        if ((idEmpleado != null && !Validador.esIdEmpleado(idEmpleado))
                || !Validador.esAnioValido(anio) || !Validador.esMesValido(mes)) {
            throw new NegocioException("Parámetros inválidos para consultar bonos (verifique año y mes 1-12).");
        }
        List<BonoModel> l = ventaDAO.consultarBonos(idEmpleado, anio, mes);
        return l == null ? new ArrayList<BonoModel>() : l;
    }

    /**
     * Registro de venta para la consola. Misma transacción que la UI: venta + detalle + pago +
     * descuento de stock + kardex se guardan juntos o no se guarda nada.
     */
    public int registrarVentaConDetalles(String idEmpleado, String idCliente, String fechaHora,
                                         double total, String estado, String metodoPago,
                                         List<DetalleVentaModel> detalles) {
        if (!Validador.esIdEmpleado(idEmpleado) || !Validador.esIdCliente(idCliente)
                || !Validador.noVacio(fechaHora) || !Validador.esPositivo(total)
                || !Validador.estaEn(estado, Validador.ESTADOS) || !Validador.esMetodoPagoValido(metodoPago)
                || detalles == null || detalles.isEmpty()) {
            System.out.println("Datos de venta inválidos.");
            return -1;
        }

        if (clienteDAO.buscarPorCodigo(idCliente) == null) {
            System.out.println("No existe un cliente con ese codigo");
            return -1;
        }

        VentaModel venta = new VentaModel(0, idEmpleado, idCliente, fechaHora, total, estado.trim().toUpperCase());
        try {
            int idVenta = ejecutarVentaTransaccional(venta, metodoPago, detalles);
            System.out.println("Venta registrada correctamente.");
            System.out.println("ID de venta generado: " + idVenta);
            return idVenta;
        } catch (NegocioException e) {
            System.out.println("Error al registrar la venta.");
            System.out.println("Se realizó rollback.");
            System.out.println("Detalle: " + e.getMessage());
            return -1;
        }
    }

    // ------------------------------------------------------------------ operaciones para la UI

    /**
     * Emite una venta completa desde el carrito de la UI. Revalida contra la BD (el stock y el precio
     * pudieron cambiar desde que se armó el carrito), calcula los subtotales con el descuento por volumen
     * de cada producto y registra todo en UNA transacción (rollback si algo falla).
     */
    public Boleta emitirVenta(EmpleadoModel vendedor, ClienteModel cliente, String metodoPago,
                              List<LineaCarrito> lineas) throws NegocioException {
        if (vendedor == null) throw new NegocioException("No hay un vendedor en sesión.");
        if (lineas == null || lineas.isEmpty()) {
            throw new NegocioException("El carrito está vacío: agrega al menos un producto antes de emitir la boleta.");
        }
        if (cliente == null) throw new NegocioException("Selecciona el cliente de la venta.");
        if (!Validador.esMetodoPagoValido(metodoPago)) throw new NegocioException("Selecciona un método de pago válido.");

        EmpleadoModel actual = empleadoDAO.buscarPorCodigo(vendedor.getIdEmpleado());
        if (actual == null || !Validador.estaEn(actual.getEstado(), Validador.ACTIVO)) {
            throw new NegocioException("Tu cuenta ya no está ACTIVA: no puedes emitir ventas.");
        }
        if (clienteDAO.buscarPorCodigo(cliente.getId_cliente()) == null) {
            throw new NegocioException("El cliente seleccionado ya no existe.");
        }

        // detalle_venta es único por (venta, variante): si una variante viene repetida se unen sus cantidades
        Map<Integer, LineaCarrito> unificadas = new LinkedHashMap<>();
        for (LineaCarrito l : lineas) {
            if (!Validador.esEnteroPositivo(l.getCantidad())) {
                throw new NegocioException("La cantidad de «" + l.getItem().getNombre() + "» debe ser mayor que 0.");
            }
            LineaCarrito previa = unificadas.get(l.getItem().getIdVariante());
            unificadas.put(l.getItem().getIdVariante(), previa == null
                    ? new LineaCarrito(l.getItem(), l.getCantidad())
                    : new LineaCarrito(l.getItem(), previa.getCantidad() + l.getCantidad()));
        }

        List<DetalleVentaModel> detalles = new ArrayList<>();
        double total = 0;
        for (LineaCarrito l : unificadas.values()) {
            String nombre = l.getItem().getNombre();
            ProductoVentaModel pv = varianteProductoDAO.buscarParaVenta(l.getItem().getIdVariante());
            if (pv == null) {
                throw new NegocioException("«" + nombre + "» (" + l.getItem().getTalla() + ", " + l.getItem().getColor()
                        + ") ya no está disponible para la venta.");
            }
            if (l.getCantidad() > pv.getStock()) {
                throw new NegocioException("Stock insuficiente para «" + nombre + "» (" + pv.getTalla() + ", " + pv.getColor()
                        + "): disponible " + pv.getStock() + ", pedido " + l.getCantidad() + ".");
            }
            if (Math.abs(pv.getPrecio() - l.getPrecioUnitario()) > 0.001) {
                throw new NegocioException("El precio de «" + nombre + "» cambió a " + Boleta.soles(pv.getPrecio())
                        + ". Actualiza el catálogo y vuelve a armar el carrito.");
            }
            ProductoModel producto = productoDAO.buscarPorCodigo(pv.getIdProducto());
            double subtotal = producto == null ? -1 : producto.calcularPrecioVenta(l.getCantidad());
            if (subtotal < 0) subtotal = Math.round(pv.getPrecio() * l.getCantidad() * 100.0) / 100.0;
            detalles.add(new DetalleVentaModel(0, 0, pv.getIdVariante(), l.getCantidad(), pv.getPrecio(), subtotal));
            total += subtotal;
        }
        total = Math.round(total * 100.0) / 100.0;
        if (!Validador.esPositivo(total)) throw new NegocioException("El total de la venta debe ser mayor que 0.");

        VentaModel venta = new VentaModel(0, vendedor.getIdEmpleado(), cliente.getId_cliente(),
                Fechas.ahora(), total, Validador.REGISTRADA);
        int idVenta = ejecutarVentaTransaccional(venta, metodoPago, detalles);
        return obtenerBoleta(idVenta);
    }

    /**
     * Anula una venta (solo ADMINISTRADOR): marca ANULADA, repone el stock y deja el kardex,
     * todo en una transacción.
     */
    public void anularVenta(EmpleadoModel actor, int idVenta, String motivo) throws NegocioException {
        exigirAdministrador(actor, "anular ventas");
        if (!Validador.noVacio(motivo)) throw new NegocioException("Indica el motivo de la anulación.");
        VentaModel v = ventaDAO.buscarPorCodigo(idVenta);
        if (v == null) throw new NegocioException("La venta #" + idVenta + " no existe.");
        if (Validador.estaEn(v.getEstado(), Validador.ANULADA)) {
            throw new NegocioException("La venta #" + idVenta + " ya está anulada.");
        }
        List<DetalleVentaModel> detalles = detallesDe(idVenta);

        String fecha = Fechas.ahora();
        String obs = "Anulación venta #" + idVenta + " por " + actor.getIdEmpleado() + ": " + motivo.trim();
        if (obs.length() > 200) obs = obs.substring(0, 200);

        try (Connection cn = DatabaseConnector.getConnection()) {
            if (cn == null) throw new NegocioException("No hay conexión con la base de datos.");
            cn.setAutoCommit(false);
            try {
                v.setEstado(Validador.ANULADA);
                if (!ventaDAO.actualizar(cn, v)) throw new NegocioException("No se pudo marcar la venta como ANULADA.");
                for (DetalleVentaModel d : detalles) {
                    if (!varianteProductoDAO.reponerStock(cn, d.getIdVariante(), d.getCantidad())) {
                        throw new NegocioException("No se pudo reponer el stock de la variante #" + d.getIdVariante() + ".");
                    }
                    int stock = varianteProductoDAO.obtenerStock(cn, d.getIdVariante());
                    if (!movimientoStockDAO.insertar(cn, new MovimientoStockModel(0, d.getIdVariante(), idVenta,
                            "ENTRADA_ANULACION", d.getCantidad(), stock, fecha, obs))) {
                        throw new NegocioException("No se pudo registrar el movimiento de stock de la variante #" + d.getIdVariante() + ".");
                    }
                }
                cn.commit();
            } catch (NegocioException e) {
                cn.rollback();
                throw new NegocioException(e.getMessage() + " La anulación fue revertida.");
            } catch (RuntimeException e) {
                cn.rollback();
                throw new NegocioException("Error inesperado al anular la venta (" + e.getMessage() + "). La anulación fue revertida.");
            }
        } catch (SQLException e) {
            throw new NegocioException("Error con la conexión/transacción: " + e.getMessage());
        }
    }

    public List<VentaModel> listarVentasDeEmpleado(String idEmpleado) {
        List<VentaModel> lista = ventaDAO.listarVentasPorIdEmpleado(idEmpleado);
        lista = lista == null ? new ArrayList<VentaModel>() : new ArrayList<>(lista);
        lista.sort(Comparator.comparingInt(VentaModel::getIdVenta).reversed());
        return lista;
    }

    public List<VentaModel> listarTodas() {
        List<VentaModel> l = ventaDAO.listarTodos();
        List<VentaModel> lista = l == null ? new ArrayList<VentaModel>() : new ArrayList<>(l);
        lista.sort(Comparator.comparingInt(VentaModel::getIdVenta).reversed());
        return lista;
    }

    public Boleta obtenerBoleta(int idVenta) throws NegocioException {
        VentaModel v = ventaDAO.buscarPorCodigo(idVenta);
        if (v == null) throw new NegocioException("La venta #" + idVenta + " no existe.");
        EmpleadoModel emp = empleadoDAO.buscarPorCodigo(v.getIdEmpleado());
        ClienteModel cli = clienteDAO.buscarPorCodigo(v.getIdCliente());
        String metodo = "—";
        List<PagoModel> pagos = pagoDAO.listarTodos();
        if (pagos != null) {
            for (PagoModel p : pagos) {
                if (p.getIdVenta() == idVenta) {
                    metodo = p.getMetodoPago();
                    break;
                }
            }
        }
        Boleta b = new Boleta(idVenta, v.getFechaHora(),
                emp == null ? v.getIdEmpleado() : emp.getNombreCompleto(),
                cli == null ? v.getIdCliente() : cli.getNombreCompleto() + " (DNI " + cli.getDni() + ")",
                metodo, v.getEstado(), v.getTotal());
        for (DetalleVentaModel d : detallesDe(idVenta)) {
            VarianteProductoModel var = varianteProductoDAO.buscarPorCodigo(d.getIdVariante());
            ProductoModel prod = var == null ? null : productoDAO.buscarPorCodigo(var.getIdProducto());
            b.agregar(new Boleta.Linea(prod == null ? "Producto (variante #" + d.getIdVariante() + ")" : prod.getNombre(),
                    var == null ? "?" : var.getTalla(), var == null ? "?" : var.getColor(),
                    d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
        }
        return b;
    }

    /** Datos del panel de auditoría (solo ADMINISTRADOR); el análisis lo hace AuditoriaService. */
    public AuditoriaService.Datos cargarAuditoria(EmpleadoModel actor) throws NegocioException {
        exigirAdministrador(actor, "consultar la auditoría");
        Map<String, String> empleados = new HashMap<>();
        List<EmpleadoModel> emps = empleadoDAO.listarTodos();
        if (emps != null) for (EmpleadoModel e : emps) empleados.put(e.getIdEmpleado(), e.getNombreCompleto());
        Map<String, String> clientes = new HashMap<>();
        List<ClienteModel> clis = clienteDAO.listarTodos();
        if (clis != null) for (ClienteModel c : clis) clientes.put(c.getId_cliente(), c.getNombreCompleto());
        Set<Integer> conDetalle = new HashSet<>();
        List<DetalleVentaModel> dets = detalleVentaDAO.listarTodos();
        if (dets != null) for (DetalleVentaModel d : dets) conDetalle.add(d.getIdVenta());
        return AuditoriaService.analizar(ventaDAO.listarTodos(), empleados, clientes, conDetalle);
    }

    // ------------------------------------------------------------------ internos

    private static void exigirAdministrador(EmpleadoModel actor, String accion) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede " + accion + ".");
        }
    }

    private List<DetalleVentaModel> detallesDe(int idVenta) {
        List<DetalleVentaModel> res = new ArrayList<>();
        List<DetalleVentaModel> todos = detalleVentaDAO.listarTodos();
        if (todos != null) {
            for (DetalleVentaModel d : todos) {
                if (d.getIdVenta() == idVenta) res.add(d);
            }
        }
        return res;
    }

    /**
     * Transacción única de una venta: venta, detalle, descuento de stock (falla si no alcanza),
     * movimiento de kardex y pago comparten la misma conexión; commit si todo sale bien, rollback si no.
     */
    private int ejecutarVentaTransaccional(VentaModel venta, String metodoPago,
                                           List<DetalleVentaModel> detalles) throws NegocioException {
        String fecha = Fechas.ahora();
        try (Connection cn = DatabaseConnector.getConnection()) {
            if (cn == null) throw new NegocioException("No hay conexión con la base de datos.");
            cn.setAutoCommit(false);
            try {
                int idVenta = ventaDAO.insertarYObtenerId(cn, venta);
                if (idVenta <= 0) {
                    throw new NegocioException("No se pudo registrar la venta en la base de datos.");
                }

                for (DetalleVentaModel detalle : detalles) {
                    detalle.setIdVenta(idVenta);

                    if (!detalleVentaDAO.insertar(cn, detalle)) {
                        throw new NegocioException("No se pudo insertar el detalle de la variante " + detalle.getIdVariante() + ".");
                    }
                    if (!varianteProductoDAO.descontarStock(cn, detalle.getIdVariante(), detalle.getCantidad())) {
                        throw new NegocioException("Stock insuficiente para la variante " + detalle.getIdVariante() + ".");
                    }
                    int stockResultante = varianteProductoDAO.obtenerStock(cn, detalle.getIdVariante());
                    if (!movimientoStockDAO.insertar(cn, new MovimientoStockModel(0, detalle.getIdVariante(), idVenta,
                            "SALIDA_VENTA", detalle.getCantidad(), stockResultante, fecha, "Venta #" + idVenta))) {
                        throw new NegocioException("No se pudo registrar el movimiento de stock de la variante " + detalle.getIdVariante() + ".");
                    }
                }

                if (!pagoDAO.insertar(cn, new PagoModel(0, idVenta, metodoPago.trim().toUpperCase(), venta.getTotal(), fecha))) {
                    throw new NegocioException("No se pudo registrar el pago de la venta.");
                }

                cn.commit();
                return idVenta;

            } catch (NegocioException e) {
                cn.rollback();
                throw new NegocioException(e.getMessage() + " La venta fue revertida y no se emitió ninguna boleta.");
            } catch (RuntimeException e) {
                cn.rollback();
                throw new NegocioException("Error inesperado al emitir la venta (" + e.getMessage()
                        + "). La venta fue revertida y no se emitió ninguna boleta.");
            }
        } catch (SQLException e) {
            throw new NegocioException("Error con la conexión/transacción: " + e.getMessage());
        }
    }
}
