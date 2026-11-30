package controllers;

import dao.MovimientoStockDAO;
import dao.impl.MovimientoStockDAOImpl;
import models.MovimientoStockModel;
import utils.Validador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MovimientoStockController {
    private final MovimientoStockDAO movimientoStockDAO = new MovimientoStockDAOImpl();

    public void registrar(int idMovimiento, int idVariante, int idVenta, String tipo,
                          int cantidad, int stockResultante, String fecha, String observacion) {
        if (!Validador.esEnteroPositivo(idVariante) || !Validador.esTipoMovimientoValido(tipo)
                || !Validador.esEnteroPositivo(cantidad) || !Validador.esEnteroNoNegativo(stockResultante)
                || !Validador.noVacio(fecha)) {
            System.out.println("Datos de movimiento de stock inválidos.");
            return;
        }
        MovimientoStockModel p = new MovimientoStockModel(idMovimiento, idVariante, idVenta,
                tipo.trim().toUpperCase(), cantidad, stockResultante, fecha.trim(),
                (observacion == null || observacion.isBlank()) ? null : observacion.trim());
        if (movimientoStockDAO.insertar(p)) {
            System.out.println("Movimiento registrado.");
        } else {
            System.out.println("No se pudo registrar el movimiento.");
        }
    }

    public void mostrarTodos() {
        for (MovimientoStockModel c : movimientoStockDAO.listarTodos()) {
            c.mostrarInformacion();
        }
    }

    public void mostrarMovimientoPorCodigo(int idMovimiento) {
        if (!Validador.esEnteroPositivo(idMovimiento)) {
            System.out.println("ID de movimiento inválido.");
            return;
        }
        MovimientoStockModel movimientoBuscado = movimientoStockDAO.buscarPorCodigo(idMovimiento);
        if (movimientoBuscado != null) {
            movimientoBuscado.mostrarInformacion();
        } else {
            System.out.println("No se pudo encontrar el movimiento");
        }
    }

    public void actualizarMovimiento(int idMovimiento, int cantidad, int stockResultante, String fecha, String observacion) {
        if (!Validador.esEnteroPositivo(idMovimiento) || !Validador.esEnteroPositivo(cantidad)
                || !Validador.esEnteroNoNegativo(stockResultante) || !Validador.noVacio(fecha)) {
            System.out.println("Datos de movimiento inválidos.");
            return;
        }
        MovimientoStockModel movimientoActualizable = movimientoStockDAO.buscarPorCodigo(idMovimiento);
        if (movimientoActualizable != null) {
            System.out.println("El movimiento fue encontrado");
            movimientoActualizable.setCantidad(cantidad);
            movimientoActualizable.setStockResultante(stockResultante);
            movimientoActualizable.setFecha(fecha.trim());
            movimientoActualizable.setObservacion((observacion == null || observacion.isBlank()) ? null : observacion.trim());
            if (movimientoStockDAO.actualizar(movimientoActualizable)) {
                System.out.println("El movimiento fue actualizado");
            } else {
                System.out.println("El movimiento no fue actualizado");
            }
        } else {
            System.out.println("No se pudo encontrar el movimiento");
        }
    }

    public void eliminarMovimiento(int idMovimiento) {
        if (!Validador.esEnteroPositivo(idMovimiento)) {
            System.out.println("ID de movimiento inválido.");
            return;
        }
        if (movimientoStockDAO.eliminar(idMovimiento)) {
            System.out.println("Se elimino el movimiento");
        } else {
            System.out.println("No se elimino el movimiento");
        }
    }

    /** Kardex de una variante (más reciente primero) para la UI. */
    public List<MovimientoStockModel> listarPorVariante(int idVariante) {
        List<MovimientoStockModel> lista = new ArrayList<>();
        List<MovimientoStockModel> todos = movimientoStockDAO.listarTodos();
        if (todos != null) {
            for (MovimientoStockModel m : todos) {
                if (m.getIdVariante() == idVariante) lista.add(m);
            }
        }
        lista.sort(Comparator.comparingInt(MovimientoStockModel::getIdMovimiento).reversed());
        return lista;
    }
}
