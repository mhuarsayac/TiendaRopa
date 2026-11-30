package ui.vista;

import models.EmpleadoModel;
import ui.App;
import ui.Tema;
import ui.Controladores;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Ventana principal del VENDEDOR: vender rápido y revisar sus propias ventas. */
public class VendedorFrame extends JFrame {

    private final Controladores ctl;
    private final PanelNuevaVenta panelVenta;
    private final PanelMisVentas panelMisVentas;

    public VendedorFrame(Controladores ctl, EmpleadoModel vendedor) {
        super("Non Conformist — Vendedor");
        this.ctl = ctl;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JButton salir = Tema.botonNeutro("Cerrar sesión");
        salir.addActionListener(e -> cerrarSesion());

        panelMisVentas = new PanelMisVentas(ctl, vendedor);
        panelVenta = new PanelNuevaVenta(ctl, vendedor, panelMisVentas::recargar);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nueva venta", panelVenta);
        tabs.addTab("Mis ventas", panelMisVentas);
        tabs.addTab("Reclamos", new PanelReclamos(ctl, vendedor));
        tabs.addTab("Reportes", new PanelReportes(ctl, vendedor));

        setLayout(new BorderLayout());
        add(Tema.cabecera(vendedor.getNombreCompleto() + "  ·  VENDEDOR", salir), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1050, 650));
        setSize(1240, 780);
        setLocationRelativeTo(null);
    }

    private void cerrarSesion() {
        if (panelVenta.tieneCarrito()) {
            int r = JOptionPane.showConfirmDialog(this, "Tienes una venta sin emitir. ¿Cerrar sesión y descartarla?",
                    "Cerrar sesión", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        App.mostrarLogin(ctl);
        dispose();
    }
}
