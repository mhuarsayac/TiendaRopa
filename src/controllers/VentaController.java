package controllers;

import dao.ClienteDAO;
import dao.ProductoDAO;
import dao.VentaDAO;
import dao.impl.ClienteDAOImpl;
import dao.impl.ProductoDAOImpl;
import dao.impl.VentaDAOImpl;
import models.BonoModel;
import models.VentaModel;

public class VentaController {
    private final VentaDAO ventaDAO = new VentaDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    public int registrar(String idEmpleado, String idCliente, String fechaHora,
                          double total, String estado) {
        if (!productoDAO.existenProductosDisponibles()) {
            System.out.println("No hay productos disponibles para realizar la venta");
            return -1;
        }

        // verifica que exista el cliente en el sistema para poder registrar su venta
        if (clienteDAO.buscarPorCodigo(idCliente) == null) {
            System.out.println("No existe un cliente con ese codigo");
            return -1;
        }

        VentaModel p = new VentaModel(0, idEmpleado, idCliente, fechaHora, total, estado);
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
        VentaModel ventaBuscado = ventaDAO.buscarPorCodigo(documento);
        if (ventaBuscado != null) {
            ventaBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar la venta");
        }
    }

    public void actualizarVenta(int idVenta, double total, String estado) {
        VentaModel ventaActualizable = ventaDAO.buscarPorCodigo(idVenta);
        if (ventaActualizable != null) {
            System.out.println("La venta fue encontrado");
            ventaActualizable.setTotal(total);
            ventaActualizable.setEstado(estado);
            if (ventaDAO.actualizar(ventaActualizable)) {
                System.out.println("La venta fue actualizado");
            } else {
                System.out.println("La venta no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar la venta");
        }
    }

    public void eliminarCliente(int idVenta) {
        if (ventaDAO.eliminar(idVenta)) {
            System.out.println("Se elimino la venta");
        } else {
            System.out.println("No se elimino la venta");
        }
    }

    public void mostrarTodosEmpleado(String idEmpleado) {
        for (VentaModel c : ventaDAO.listarVentasPorIdEmpleado(idEmpleado)) {
            c.mostrarInformacion();
        }
    }

    public void consultarBonos(String idEmpleado, int anio, int mes) {
        for (BonoModel b : ventaDAO.consultarBonos(idEmpleado, anio, mes)) {
            b.mostrarInformacion();
        }
    }
}
