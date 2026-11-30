package ui;

import models.EmpleadoModel;
import ui.vista.AdminFrame;
import ui.vista.LoginFrame;
import ui.vista.VendedorFrame;
import utils.Validador;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Arranque de la interfaz gráfica; lo invoca Main (sin argumentos). */
public final class App {

    private App() { }

    public static void iniciar() {
        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            mostrarLogin(new Controladores());
        });
    }

    public static void mostrarLogin(Controladores ctl) {
        new LoginFrame(ctl).setVisible(true);
    }

    /** Redirige según el rol del empleado (EmpleadoModel.getTipo()). */
    public static void abrirPanel(Controladores ctl, EmpleadoModel empleado) {
        JFrame frame = Validador.estaEn(empleado.getTipo(), "ADMINISTRADOR")
                ? new AdminFrame(ctl, empleado)
                : new VendedorFrame(ctl, empleado);
        frame.setVisible(true);
    }
}
