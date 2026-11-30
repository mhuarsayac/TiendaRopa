package ui.vista;

import models.EmpleadoModel;
import ui.App;
import ui.Tema;
import ui.Controladores;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;

/** Ventana principal del ADMINISTRADOR: empleados, control y auditoría, productos/stock y reclamos. */
public class AdminFrame extends JFrame {

    public AdminFrame(Controladores ctl, EmpleadoModel admin) {
        super("Non Conformist — Administrador");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JButton salir = Tema.botonNeutro("Cerrar sesión");
        salir.addActionListener(e -> {
            App.mostrarLogin(ctl);
            dispose();
        });

        final JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Empleados", new PanelEmpleados(ctl, admin));
        tabs.addTab("Control y auditoría", new PanelAuditoria(ctl, admin));
        tabs.addTab("Clientes", new PanelClientes(ctl, admin));
        tabs.addTab("Productos y stock", new PanelProductos(ctl, admin));
        tabs.addTab("Reclamos", new PanelReclamos(ctl, admin));
        tabs.addTab("Reportes", new PanelReportes(ctl, admin));
        // al cambiar de pestaña se refrescan sus datos (ventas nuevas, stock, etc.)
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Recargable) ((Recargable) c).recargar();
        });

        setLayout(new BorderLayout());
        add(Tema.cabecera(admin.getNombreCompleto() + "  ·  ADMINISTRADOR", salir), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setMinimumSize(new Dimension(1050, 650));
        setSize(1240, 780);
        setLocationRelativeTo(null);
    }
}
