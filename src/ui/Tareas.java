package ui;

import utils.NegocioException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Ejecuta el trabajo pesado (consultas a la BD) fuera del hilo de Swing y devuelve el resultado al EDT,
 * para que la ventana nunca se congele y los ActionListener no contengan lógica de negocio.
 */
public final class Tareas {

    private Tareas() { }

    public static <T> void ejecutar(Component padre, Callable<T> trabajo, Consumer<T> alExito) {
        ejecutar(padre, trabajo, alExito, null);
    }

    public static <T> void ejecutar(final Component padre, final Callable<T> trabajo,
                                    final Consumer<T> alExito, final Consumer<Throwable> alError) {
        final Window ventana = padre == null ? null : SwingUtilities.getWindowAncestor(padre) != null
                ? SwingUtilities.getWindowAncestor(padre)
                : (padre instanceof Window ? (Window) padre : null);
        if (ventana != null) ventana.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                if (ventana != null) ventana.setCursor(Cursor.getDefaultCursor());
                try {
                    T resultado = get();
                    try {
                        alExito.accept(resultado);
                    } catch (RuntimeException e) {
                        mostrarError(padre, e);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause() == null ? e : e.getCause();
                    if (alError != null) alError.accept(causa);
                    else mostrarError(padre, causa);
                }
            }
        }.execute();
    }

    public static void mostrarError(Component padre, Throwable t) {
        if (t instanceof NegocioException) {
            JOptionPane.showMessageDialog(padre, t.getMessage(), "No se pudo completar", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String detalle = t.getClass().getSimpleName() + (t.getMessage() != null ? ": " + t.getMessage() : "");
        JOptionPane.showMessageDialog(padre,
                "Ocurrió un error al acceder a los datos.\n"
                        + "Revisa que MySQL esté encendido y que DatabaseConnector tenga los datos correctos.\n\n"
                        + "Detalle: " + detalle,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Non Conformist", JOptionPane.INFORMATION_MESSAGE);
    }
}
