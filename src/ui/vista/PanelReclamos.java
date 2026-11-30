package ui.vista;

import models.ClienteModel;
import models.EmpleadoModel;
import models.ReclamoModel;
import ui.Tareas;
import ui.Tema;
import utils.Fechas;
import ui.Controladores;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Consulta de reclamos de clientes, con su descripción y respuesta. */
public class PanelReclamos extends JPanel implements Recargable {

    private static class Datos {
        List<ReclamoModel> reclamos;
        Map<String, String> clientes;
    }

    private final Controladores ctl;
    private final EmpleadoModel actor;
    private final boolean admin;
    private Datos datos;
    private boolean cargando;

    private final TablaSimple<ReclamoModel> tabla =
            new TablaSimple<>("N°", "Fecha", "Cliente", "Venta", "Registró", "Tipo", "Estado");
    private final JComboBox<String> cbEstado =
            new JComboBox<>(new String[]{"Todos", "PENDIENTE", "EN_PROCESO", "RESUELTO", "RECHAZADO"});
    private final JTextArea txtDetalle = new JTextArea(5, 40);
    private final JLabel lblConteo = Tema.suave(" ");

    public PanelReclamos(Controladores ctl, EmpleadoModel actor) {
        this.ctl = ctl;
        this.actor = actor;
        this.admin = Validador.esAdministrador(actor.getTipo());
        setLayout(new BorderLayout(0, 10));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnActualizar = Tema.botonNeutro("Actualizar");
        btnActualizar.addActionListener(e -> recargar());
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Estado"));
        filtros.add(cbEstado);
        JButton btnNuevo = Tema.botonPrimario("Nuevo reclamo…");
        btnNuevo.addActionListener(e -> nuevoReclamo());
        JButton btnResponder = Tema.botonNeutro("Responder / cambiar estado…");
        btnResponder.addActionListener(e -> responder());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnNuevo);
        if (admin) acciones.add(btnResponder);   // el Controller también lo exige: solo el administrador resuelve
        acciones.add(btnActualizar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(filtros, BorderLayout.WEST);
        barra.add(acciones, BorderLayout.EAST);
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Reclamos de clientes"), BorderLayout.NORTH);
        norte.add(barra, BorderLayout.CENTER);
        norte.add(lblConteo, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        tabla.ancho(0, 50).ancho(1, 140).ancho(2, 200).ancho(3, 80).ancho(4, 90).ancho(5, 170).ancho(6, 100);
        tabla.estado(6);
        txtDetalle.setEditable(false);
        txtDetalle.setLineWrap(true);
        txtDetalle.setWrapStyleWord(true);
        txtDetalle.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JPanel detalle = new JPanel(new BorderLayout(0, 6));
        detalle.setOpaque(false);
        detalle.add(Tema.subtitulo("Detalle"), BorderLayout.NORTH);
        detalle.add(new JScrollPane(txtDetalle), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabla), detalle);
        split.setBorder(null);
        split.setResizeWeight(0.65);
        split.setDividerLocation(330);
        add(split, BorderLayout.CENTER);

        cbEstado.addActionListener(e -> {
            if (!cargando) aplicarFiltro();
        });
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalle();
        });
        recargar();
    }

    @Override
    public void recargar() {
        Tareas.ejecutar(this, () -> {
            Datos d = new Datos();
            d.reclamos = ctl.reclamos.listarPara(actor);
            d.clientes = ctl.clientes.nombresDeClientes();
            return d;
        }, d -> {
            datos = d;
            aplicarFiltro();
        });
    }

    private void aplicarFiltro() {
        if (datos == null) return;
        String est = (String) cbEstado.getSelectedItem();
        List<ReclamoModel> lista = new ArrayList<>();
        for (ReclamoModel r : datos.reclamos) {
            if ("Todos".equals(est) || Validador.estaEn(r.getEstado(), est)) lista.add(r);
        }
        tabla.cargar(lista, r -> new Object[]{r.getIdReclamo(), Fechas.corta(r.getFechaRegistro()),
                datos.clientes.getOrDefault(r.getIdCliente(), r.getIdCliente()),
                r.getIdVenta() > 0 ? String.format("B-%06d", r.getIdVenta()) : "—",
                r.getIdEmpleadoRegistro(), r.getTipo(), r.getEstado()});
        lblConteo.setText(lista.size() + " reclamo(s)");
        mostrarDetalle();
    }

    private void mostrarDetalle() {
        ReclamoModel r = tabla.seleccionado();
        if (r == null) {
            txtDetalle.setText("Selecciona un reclamo para ver su detalle.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Descripción:\n").append(r.getDescripcion() == null ? "" : r.getDescripcion()).append("\n\n");
        sb.append("Respuesta:\n").append(Validador.noVacio(r.getRespuesta()) ? r.getRespuesta() : "(sin respuesta todavía)");
        if (Validador.noVacio(r.getFechaResolucion())) {
            sb.append("\n\nResuelto el ").append(Fechas.corta(r.getFechaResolucion()));
            if (Validador.noVacio(r.getIdEmpleadoResolucion())) sb.append(" por ").append(r.getIdEmpleadoResolucion());
        }
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private void nuevoReclamo() {
        final ClienteModel cliente = SelectorClienteDialog.elegir(this, ctl);
        if (cliente == null) return;
        boolean ok = FormularioDialog.de(this, "Nuevo reclamo · " + cliente.getNombreCompleto(), v -> {
                    int venta = 0;
                    if (!v.get("venta").isEmpty()) {
                        try {
                            venta = Integer.parseInt(v.get("venta").replaceAll("(?i)^B-0*", ""));
                        } catch (NumberFormatException ex) {
                            throw new utils.NegocioException("El N° de boleta debe ser un número (ej. 12 o B-000012).");
                        }
                    }
                    ctl.reclamos.registrarNuevo(actor, cliente.getId_cliente(), venta, v.get("tipo"), v.get("descripcion"));
                })
                .combo("tipo", "Tipo", Validador.TIPOS_RECLAMO)
                .texto("venta", "N° de boleta (opcional)")
                .area("descripcion", "Descripción")
                .mostrar();
        if (ok) recargar();
    }

    private void responder() {
        final ReclamoModel r = tabla.seleccionado();
        if (r == null) {
            Tareas.aviso(this, "Selecciona un reclamo de la tabla.");
            return;
        }
        boolean ok = FormularioDialog.de(this, "Reclamo N° " + r.getIdReclamo(),
                        v -> ctl.reclamos.resolver(actor, r.getIdReclamo(), v.get("estado"), v.get("respuesta")))
                .combo("estado", "Nuevo estado", "EN_PROCESO", "RESUELTO", "RECHAZADO")
                .area("respuesta", "Respuesta al cliente")
                .mostrar();
        if (ok) recargar();
    }
}
