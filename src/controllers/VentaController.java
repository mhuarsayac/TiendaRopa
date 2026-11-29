package controllers;

import dao.*;
import dao.impl.*;
import models.BonoModel;
import models.DetalleVentaModel;
import models.VentaModel;
import services.DatabaseConnector;
import utils.Validador;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class VentaController {
    private final VentaDAO ventaDAO = new VentaDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final DetalleVentaDAO detalleVentaDAO = new DetalleVentaDAOImpl();
    private final VarianteProductoDAO varianteProductoDAO = new VarianteProductoDAOImpl();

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

    public void actualizarVenta(int idVenta, double total, String estado) {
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

    public void eliminarVenta(int idVenta) {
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

    public void eliminarCliente(int idVenta) {
        eliminarVenta(idVenta);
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
        if ((idEmpleado != null && !Validador.esIdEmpleado(idEmpleado))
                || !Validador.esAnioValido(anio) || !Validador.esMesValido(mes)) {
            System.out.println("Parámetros inválidos para consultar bonos (verifique año y mes 1-12).");
            return;
        }
        for (BonoModel b : ventaDAO.consultarBonos(idEmpleado, anio, mes)) {
            b.mostrarInformacion();
        }
    }

    public int registrarVentaConDetalles(String idEmpleado, String idCliente, String fechaHora,
                                         double total, String estado, List<DetalleVentaModel> detalles) {
        if (!Validador.esIdEmpleado(idEmpleado) || !Validador.esIdCliente(idCliente)
                || !Validador.noVacio(fechaHora) || !Validador.esPositivo(total)
                || !Validador.estaEn(estado, Validador.ESTADOS) || detalles == null || detalles.isEmpty()) {
            System.out.println("Datos de venta inválidos.");
            return -1;
        }

        if (clienteDAO.buscarPorCodigo(idCliente) == null) {
            System.out.println("No existe un cliente con ese codigo");
            return -1;
        }

        VentaModel venta = new VentaModel(0, idEmpleado, idCliente, fechaHora, total, estado);

        try (Connection cn = DatabaseConnector.getConnection()) {

            cn.setAutoCommit(false);

            try {

                int idVenta = ventaDAO.insertarYObtenerId(cn, venta);

                if (idVenta == -1) {
                    throw new SQLException("No se pudo obtener el ID de la venta.");
                }

                for (DetalleVentaModel detalle : detalles) {

                    detalle.setIdVenta(idVenta);

                    if (!detalleVentaDAO.insertar(cn, detalle)) {
                        throw new SQLException("No se pudo insertar el detalle.");
                    }

                    if (!varianteProductoDAO.descontarStock(cn, detalle.getIdVariante(), detalle.getCantidad())) {
                        throw new SQLException("Stock insuficiente para la variante " + detalle.getIdVariante());
                    }
                }

                cn.commit();

                System.out.println("Venta registrada correctamente.");
                System.out.println("ID de venta generado: " + idVenta);

                return idVenta;

            } catch (Exception e) {

                cn.rollback();

                System.out.println("Error al registrar la venta.");
                System.out.println("Se realizó rollback.");
                System.out.println("Detalle: " + e.getMessage());

                return -1;
            }
        } catch (SQLException e) {
            System.out.println("Error con la conexión/transacción: " + e.getMessage());
            return -1;
        }
    }
}
