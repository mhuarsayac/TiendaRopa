package ui.vista;

import models.VentaModel;
import ui.Tareas;
import ui.Tema;
import services.AuditoriaService;
import services.AuditoriaService.Alerta;
import services.AuditoriaService.ResumenVendedor;
import utils.Fechas;
import ui.Controladores;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Control y auditoría: todas las ventas (registradas/anuladas), resumen por vendedor y alertas sospechosas. */
public class PanelAuditoria extends JPanel implements Recargable {

    private final Controladores ctl;
    private final models.EmpleadoModel admin;
    private AuditoriaService.Datos datos;
    private final List<String> idsEmpleado = new ArrayList<>();
    private boolean cargando;

    private final TablaSimple<VentaModel> tablaVentas =
            new TablaSimple<>("N° boleta", "Fecha", "Vendedor", "Cliente", "Total", "Estado");
    private final TablaSimple<ResumenVendedor> tablaResumen =
            new TablaSimple<>("Vendedor", "Registradas", "Anuladas", "% anuladas", "Total vendido", "Ticket prom.");
    private final TablaSimple<Alerta> tablaAlertas =
            new TablaSimple<>("Nivel", "Tipo", "Vendedor", "Venta", "Detalle");
    private final JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Todas", "REGISTRADA", "ANULADA"});
    private final JComboBox<String> cbEmpleado = new JComboBox<>();
    private final JLabel lblTotales = Tema.suave(" ");
    private final JButton btnBoleta = Tema.botonNeutro("Ver boleta");
    private final JButton btnAnular = Tema.boton("Anular venta…", Tema.PELIGRO);
    private final JTabbedPane tabsInferior = new JTabbedPane();

    public PanelAuditoria(Controladores ctl, models.EmpleadoModel admin) {
        this.ctl = ctl;
        this.admin = admin;
        setLayout(new BorderLayout(0, 10));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnActualizar = Tema.botonNeutro("Actualizar");
        btnActualizar.addActionListener(e -> recargar());
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Estado"));
        filtros.add(cbEstado);
        filtros.add(new JLabel("Vendedor"));
        cbEmpleado.setPreferredSize(new java.awt.Dimension(210, 30));
        filtros.add(cbEmpleado);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnBoleta);
        acciones.add(btnAnular);
        acciones.add(btnActualizar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(filtros, BorderLayout.WEST);
        barra.add(acciones, BorderLayout.EAST);
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Control y auditoría de ventas"), BorderLayout.NORTH);
        norte.add(barra, BorderLayout.CENTER);
        norte.add(lblTotales, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        tablaVentas.ancho(0, 90).ancho(1, 140).ancho(2, 200).ancho(3, 200).ancho(4, 100).ancho(5, 100);
        tablaVentas.moneda(4).estado(5);
        tablaResumen.ancho(0, 220);
        tablaResumen.derecha(1, 2, 3).moneda(4, 5);
        tablaAlertas.ancho(0, 60).ancho(1, 140).ancho(2, 200).ancho(3, 80).ancho(4, 480);
        tablaAlertas.estado(0);
        tabsInferior.addTab("Resumen por vendedor", new JScrollPane(tablaResumen));
        tabsInferior.addTab("Alertas (0)", new JScrollPane(tablaAlertas));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tablaVentas), tabsInferior);
        split.setBorder(null);
        split.setResizeWeight(0.6);
        split.setDividerLocation(300);
        add(split, BorderLayout.CENTER);

        cbEstado.addActionListener(e -> {
            if (!cargando) aplicarFiltro();
        });
        cbEmpleado.addActionListener(e -> {
            if (!cargando) aplicarFiltro();
        });
        tablaVentas.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        tablaVentas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verBoleta(tablaVentas.seleccionado() == null ? null : tablaVentas.seleccionado().getIdVenta());
            }
        });
        tablaAlertas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Alerta a = tablaAlertas.seleccionado();
                if (e.getClickCount() == 2 && a != null) verBoleta(a.idVenta);
            }
        });
        btnBoleta.addActionListener(e -> verBoleta(tablaVentas.seleccionado() == null ? null : tablaVentas.seleccionado().getIdVenta()));
        btnAnular.addActionListener(e -> anular());
        actualizarBotones();
        recargar();
    }

    @Override
    public void recargar() {
        Tareas.ejecutar(this, () -> ctl.ventas.cargarAuditoria(admin), d -> {
            datos = d;
            cargando = true;
            Object previo = cbEmpleado.getSelectedItem();
            cbEmpleado.removeAllItems();
            idsEmpleado.clear();
            cbEmpleado.addItem("Todos los vendedores");
            idsEmpleado.add(null);
            for (ResumenVendedor r : d.resumen) {
                cbEmpleado.addItem(r.nombre);
                idsEmpleado.add(r.idEmpleado);
            }
            if (previo != null) cbEmpleado.setSelectedItem(previo);
            if (cbEmpleado.getSelectedItem() == null) cbEmpleado.setSelectedIndex(0);
            cargando = false;

            tablaResumen.cargar(d.resumen, r -> new Object[]{r.nombre, r.registradas, r.anuladas,
                    Math.round(r.getTasaAnulacion() * 100) + " %", r.totalVendido, r.getTicketPromedio()});
            tablaAlertas.cargar(d.alertas, a -> new Object[]{a.nivel, a.tipo, a.empleado,
                    a.idVenta == null ? "—" : String.format("B-%06d", a.idVenta), a.detalle});
            tabsInferior.setTitleAt(1, (d.alertas.isEmpty() ? "" : "⚠ ") + "Alertas (" + d.alertas.size() + ")");
            aplicarFiltro();
        });
    }

    private void aplicarFiltro() {
        if (datos == null) return;
        String est = (String) cbEstado.getSelectedItem();
        int i = cbEmpleado.getSelectedIndex();
        String idEmp = i >= 0 && i < idsEmpleado.size() ? idsEmpleado.get(i) : null;
        List<VentaModel> lista = new ArrayList<>();
        int reg = 0;
        int anul = 0;
        double total = 0;
        for (VentaModel v : datos.ventas) {
            if (!"Todas".equals(est) && !Validador.estaEn(v.getEstado(), est)) continue;
            if (idEmp != null && !idEmp.equals(v.getIdEmpleado())) continue;
            lista.add(v);
            if (Validador.estaEn(v.getEstado(), Validador.ANULADA)) anul++;
            else {
                reg++;
                total += v.getTotal();
            }
        }
        tablaVentas.cargar(lista, v -> new Object[]{
                String.format("B-%06d", v.getIdVenta()), Fechas.corta(v.getFechaHora()),
                datos.nombresEmpleado.getOrDefault(v.getIdEmpleado(), v.getIdEmpleado()),
                datos.nombresCliente.getOrDefault(v.getIdCliente(), v.getIdCliente()), v.getTotal(), v.getEstado()});
        lblTotales.setText(lista.size() + " venta(s) · " + reg + " registradas · " + anul + " anuladas · "
                + Tema.soles(total) + " vendidos (sin contar anuladas)");
        actualizarBotones();
    }

    private void actualizarBotones() {
        VentaModel v = tablaVentas.seleccionado();
        btnBoleta.setEnabled(v != null);
        btnAnular.setEnabled(v != null && !Validador.estaEn(v.getEstado(), Validador.ANULADA));
    }

    private void verBoleta(final Integer idVenta) {
        if (idVenta == null) return;
        Tareas.ejecutar(this, () -> ctl.ventas.obtenerBoleta(idVenta), b -> BoletaDialog.mostrar(this, b));
    }

    private void anular() {
        final VentaModel v = tablaVentas.seleccionado();
        if (v == null) return;
        String numero = String.format("B-%06d", v.getIdVenta());
        String motivo = JOptionPane.showInputDialog(this,
                "Motivo de la anulación de " + numero + " (" + Tema.soles(v.getTotal()) + ")\nSe repondrá el stock de sus productos.",
                "Anular venta", JOptionPane.QUESTION_MESSAGE);
        if (motivo == null) return;
        if (motivo.trim().isEmpty()) {
            Tareas.aviso(this, "Debes indicar el motivo de la anulación.");
            return;
        }
        final String m = motivo.trim();
        int ok = JOptionPane.showConfirmDialog(this, "¿Anular la boleta " + numero + "? Esta acción no se puede deshacer.",
                "Confirmar anulación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        Tareas.ejecutar(this, () -> {
            ctl.ventas.anularVenta(admin, v.getIdVenta(), m);
            return Boolean.TRUE;
        }, r -> {
            Tareas.aviso(this, "La boleta " + numero + " fue anulada y el stock repuesto.");
            recargar();
        }, err -> {
            Tareas.mostrarError(this, err);
            recargar();
        });
    }
}
