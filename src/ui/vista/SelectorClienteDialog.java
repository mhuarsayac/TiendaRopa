package ui.vista;

import models.ClienteModel;
import ui.Controladores;
import ui.Tareas;
import ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

/** Busca y elige un cliente (por código, DNI o nombre). */
public class SelectorClienteDialog extends JDialog {

    private static class Datos {
        List<ClienteModel> clientes;
        Map<String, String> niveles;
    }

    private final Controladores ctl;
    private final JTextField tfBuscar = new JTextField();
    private final TablaSimple<ClienteModel> tabla = new TablaSimple<>("Código", "DNI", "Cliente", "Nivel", "Teléfono");
    private final JLabel lblInfo = Tema.suave(" ");
    private final JButton btnElegir = Tema.botonPrimario("Seleccionar");
    private final JButton btnNuevo = Tema.botonNeutro("Registrar cliente nuevo…");
    private Map<String, String> niveles;
    private ClienteModel elegido;

    public static ClienteModel elegir(Component padre, Controladores ctl) {
        Window w = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        SelectorClienteDialog d = new SelectorClienteDialog(w, ctl);
        d.setVisible(true);
        return d.elegido;
    }

    private SelectorClienteDialog(Window padre, Controladores ctl) {
        super(padre, "Buscar cliente", Dialog.ModalityType.APPLICATION_MODAL);
        this.ctl = ctl;

        JButton btnBuscar = Tema.botonNeutro("Buscar");
        JPanel norte = new JPanel(new BorderLayout(8, 6));
        norte.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        norte.add(Tema.suave("Escribe el código, DNI o nombre del cliente"), BorderLayout.NORTH);
        norte.add(tfBuscar, BorderLayout.CENTER);
        norte.add(btnBuscar, BorderLayout.EAST);

        tabla.ancho(0, 80).ancho(1, 90).ancho(2, 240).ancho(3, 80).ancho(4, 100);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton cancelar = Tema.botonNeutro("Cancelar");
        JPanel sur = new JPanel(new BorderLayout());
        sur.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
        sur.add(lblInfo, BorderLayout.WEST);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.add(btnNuevo);
        botones.add(cancelar);
        botones.add(btnElegir);
        sur.add(botones, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnBuscar);
        setSize(640, 460);
        setLocationRelativeTo(padre);

        btnBuscar.addActionListener(e -> buscar());
        btnElegir.addActionListener(e -> confirmar());
        btnNuevo.addActionListener(e -> registrarNuevo());
        cancelar.addActionListener(e -> dispose());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) confirmar();
            }
        });
        tabla.getSelectionModel().addListSelectionListener(e -> btnElegir.setEnabled(tabla.seleccionado() != null));
        btnElegir.setEnabled(false);
        buscar();
    }

    private void buscar() {
        final String texto = tfBuscar.getText();
        lblInfo.setText("Buscando…");
        Tareas.ejecutar(this, () -> {
            Datos d = new Datos();
            d.clientes = ctl.clientes.buscar(texto);
            d.niveles = ctl.clientes.nombresDeNivel();
            return d;
        }, d -> {
            niveles = d.niveles;
            tabla.cargar(d.clientes, c -> new Object[]{
                    c.getId_cliente(), c.getDni(), c.getNombreCompleto(),
                    niveles.getOrDefault(c.getId_nivel_cliente(), c.getId_nivel_cliente()),
                    c.getTelefono() == null ? "" : c.getTelefono()});
            lblInfo.setText(d.clientes.isEmpty()
                    ? "Sin resultados: puedes registrarlo como cliente nuevo."
                    : d.clientes.size() + " cliente(s) encontrado(s)");
            tabla.seleccionarPrimera();
        });
    }

    /** Cliente no encontrado: se registra y la venta continúa con él ya seleccionado. */
    private void registrarNuevo() {
        String t = tfBuscar.getText().trim();
        ClienteModel nuevo = RegistrarClienteDialog.registrar(this, ctl, t.matches("\\d{8}") ? t : null);
        if (nuevo != null) {
            elegido = nuevo;
            dispose();
        }
    }

    private void confirmar() {
        ClienteModel c = tabla.seleccionado();
        if (c == null) return;
        elegido = c;
        dispose();
    }
}
