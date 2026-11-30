package ui.vista;

import models.ClienteModel;
import models.EmpleadoModel;
import ui.Controladores;
import ui.Tareas;
import ui.Tema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

/** Clientes (administrador): búsqueda, alta (mismo diálogo que usa el vendedor en la venta) y corrección de contacto. */
public class PanelClientes extends JPanel implements Recargable {

    private final Controladores ctl;
    private final EmpleadoModel admin;
    private final TablaSimple<ClienteModel> tabla = new TablaSimple<>(
            "Código", "DNI", "Nombre completo", "Teléfono", "Correo", "Distrito", "Nivel", "Registro");
    private final JTextField tfBuscar = new JTextField(22);
    private final JLabel lblConteo = Tema.suave(" ");
    private Map<String, String> niveles = new java.util.HashMap<>();

    public PanelClientes(Controladores ctl, EmpleadoModel admin) {
        this.ctl = ctl;
        this.admin = admin;
        setLayout(new BorderLayout(0, 10));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton nuevo = Tema.botonPrimario("Nuevo cliente…");
        nuevo.addActionListener(e -> {
            if (RegistrarClienteDialog.registrar(this, ctl, null) != null) recargar();
        });
        JButton editar = Tema.botonNeutro("Editar contacto…");
        editar.addActionListener(e -> editar());
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Buscar (código, DNI o nombre)"));
        filtros.add(tfBuscar);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(nuevo);
        acciones.add(editar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(filtros, BorderLayout.WEST);
        barra.add(acciones, BorderLayout.EAST);
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Clientes"), BorderLayout.NORTH);
        norte.add(barra, BorderLayout.CENTER);
        norte.add(lblConteo, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tfBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { recargar(); }
            @Override public void removeUpdate(DocumentEvent e) { recargar(); }
            @Override public void changedUpdate(DocumentEvent e) { recargar(); }
        });
        recargar();
    }

    @Override
    public void recargar() {
        final String q = tfBuscar.getText();
        Tareas.ejecutar(this, () -> {
            niveles = ctl.clientes.nombresDeNivel();
            return ctl.clientes.buscar(q);
        }, lista -> {
            tabla.cargar(lista, c -> new Object[]{c.getId_cliente(), c.getDni(), c.getNombreCompleto(),
                    nv(c.getTelefono()), nv(c.getCorreo()), nv(c.getDistrito()),
                    niveles.getOrDefault(c.getId_nivel_cliente(), c.getId_nivel_cliente()), c.getFechaRegistro()});
            lblConteo.setText(lista.size() + " cliente(s)");
        });
    }

    private static String nv(String s) { return s == null ? "—" : s; }

    private void editar() {
        final ClienteModel c = tabla.seleccionado();
        if (c == null) {
            Tareas.aviso(this, "Selecciona un cliente de la tabla.");
            return;
        }
        boolean ok = FormularioDialog.de(this, "Editar contacto · " + c.getNombreCompleto(), v ->
                        ctl.clientes.actualizarContacto(admin, c.getId_cliente(), v.get("direccion"), v.get("distrito"),
                                v.get("telefono"), v.get("correo")))
                .texto("direccion", "Dirección", c.getDireccion())
                .texto("distrito", "Distrito", c.getDistrito())
                .texto("telefono", "Teléfono", c.getTelefono())
                .texto("correo", "Correo", c.getCorreo())
                .mostrar();
        if (ok) recargar();
    }
}
