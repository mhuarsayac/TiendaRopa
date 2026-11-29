package controllers;

import dao.PagoDAO;
import dao.impl.PagoDAOImpl;
import models.PagoModel;
import utils.Validador;

public class PagoController {
    private final PagoDAO pagoDAO = new PagoDAOImpl();

    public void registrar(int idPago, int idVenta, String metodoPago, double monto, String fechaPago) {
        if (!Validador.esEnteroPositivo(idVenta) || !Validador.esMetodoPagoValido(metodoPago)
                || !Validador.esPositivo(monto) || !Validador.noVacio(fechaPago)) {
            System.out.println("Datos de pago inválidos (verifique método de pago y monto > 0).");
            return;
        }
        PagoModel p = new PagoModel(idPago, idVenta, metodoPago.trim().toUpperCase(), monto, fechaPago.trim());
        if (pagoDAO.insertar(p)) {
            System.out.println("Pago registrado.");
        } else {
            System.out.println("No se pudo registrar el pago.");
        }
    }

    public void mostrarTodos() {
        for (PagoModel c : pagoDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarPagoPorCodigo(int idPago) {
        if (!Validador.esEnteroPositivo(idPago)) {
            System.out.println("ID de pago inválido.");
            return;
        }
        PagoModel pagoBuscado = pagoDAO.buscarPorCodigo(idPago);
        if (pagoBuscado != null) {
            pagoBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el pago");
        }
    }

    public void actualizarPago(int idPago, String metodoPago, double monto, String fechaPago) {
        if (!Validador.esEnteroPositivo(idPago) || !Validador.esMetodoPagoValido(metodoPago)
                || !Validador.esPositivo(monto) || !Validador.noVacio(fechaPago)) {
            System.out.println("Datos de pago inválidos.");
            return;
        }
        PagoModel pagoActualizable = pagoDAO.buscarPorCodigo(idPago);
        if (pagoActualizable != null) {
            System.out.println("El pago fue encontrado");
            pagoActualizable.setMetodoPago(metodoPago.trim().toUpperCase());
            pagoActualizable.setMonto(monto);
            pagoActualizable.setFechaPago(fechaPago.trim());
            if (pagoDAO.actualizar(pagoActualizable)) {
                System.out.println("El pago fue actualizado");
            } else {
                System.out.println("El pago no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el pago");
        }
    }

    public void eliminarPago(int idPago) {
        if (!Validador.esEnteroPositivo(idPago)) {
            System.out.println("ID de pago inválido.");
            return;
        }
        if (pagoDAO.eliminar(idPago)) {
            System.out.println("Se elimino el pago");
        } else {
            System.out.println("No se elimino el pago");
        }
    }
}
