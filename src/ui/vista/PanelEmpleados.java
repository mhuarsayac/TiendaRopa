package ui.vista;

import models.BonoModel;
import models.EmpleadoModel;
import models.VentaModel;
import ui.Tareas;
import ui.Tema;
import utils.Fechas;
import ui.Controladores;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gestión de empleados: lista, rendimiento de ventas, cambio de estado, salario/bono y bonos del mes. */
public class PanelEmpleados extends JPanel implements Recargable {

    private static class Datos {
        List<EmpleadoModel> empleados;
        List<VentaModel> ventas;
        Map<String, String> clientes;
    }

    private final Controladores ctl;
    private final EmpleadoModel admin;
    private Datos datos;

    private final TablaSimple<EmpleadoModel> tabla = new TablaSimple<>(
            "ID", "Empleado", "DNI", "Rol", "Estado", "Salario", "Bono", "Contratación", "Ventas", "Total vendido");
    private final TablaSimple<VentaModel> tablaVentas = new TablaSimple<>("N° boleta", "Fecha", "Cliente", "Total", "Estado");
    private final JLabel lblRendimiento = Tema.subtitulo("Selecciona un empleado para ver su rendimiento");
    private final JLabel lblDetalle = Tema.suave(" ");
    private final JButton btnEstado = Tema.botonPrimario("Cambiar estado…");
    private final JButton btnPago = Tema.botonNeutro("Salario y bono…");
    private final JButton btnBonos = Tema.botonNeutro("Bonos del mes…");
    private final JButton btnBoleta = Tema.botonNeutro("Ver boleta");

    public PanelEmpleados(Controladores ctl, EmpleadoModel admin) {
        this.ctl = ctl;
        this.admin = admin;
        setLayout(new BorderLayout(0, 10));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnActualizar = Tema.botonNeutro("Actualizar");
        btnActualizar.addActionListener(e -> recargar());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        JButton btnNuevo = Tema.botonPrimario("Nuevo empleado…");
        btnNuevo.addActionListener(e -> nuevoEmpleado());
        acciones.add(btnNuevo);
        acciones.add(btnEstado);
        acciones.add(btnPago);
        acciones.add(btnBonos);
        acciones.add(btnActualizar);
        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Empleados"), BorderLayout.WEST);
        norte.add(acciones, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        tabla.ancho(0, 70).ancho(1, 200).ancho(2, 80).ancho(3, 110).ancho(4, 95)
                .ancho(5, 80).ancho(6, 70).ancho(7, 95).ancho(8, 55).ancho(9, 100);
        tabla.estado(4).moneda(5, 6, 9).derecha(8);

        tablaVentas.ancho(0, 90).ancho(1, 140).ancho(2, 240).ancho(3, 100).ancho(4, 100);
        tablaVentas.moneda(3).estado(4);

        JPanel abajo = new JPanel(new BorderLayout(0, 6));
        abajo.setOpaque(false);
        JPanel cabAbajo = new JPanel(new BorderLayout());
        cabAbajo.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(lblRendimiento);
        textos.add(lblDetalle);
        cabAbajo.add(textos, BorderLayout.WEST);
        cabAbajo.add(btnBoleta, BorderLayout.EAST);
        abajo.add(cabAbajo, BorderLayout.NORTH);
        abajo.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabla), abajo);
        split.setBorder(null);
        split.setResizeWeight(0.5);
        split.setDividerLocation(260);
        add(split, BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarRendimiento();
        });
        tablaVentas.getSelectionModel().addListSelectionListener(e -> btnBoleta.setEnabled(tablaVentas.seleccionado() != null));
        tablaVentas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verBoleta();
            }
        });
        btnEstado.addActionListener(e -> cambiarEstado());
        btnPago.addActionListener(e -> editarPago());
        btnBonos.addActionListener(e -> bonosDelMes());
        btnBoleta.addActionListener(e -> verBoleta());
        btnBoleta.setEnabled(false);
        actualizarBotones();
        recargar();
    }

    @Override
    public void recargar() {
        final String idSeleccionado = tabla.seleccionado() == null ? null : tabla.seleccionado().getIdEmpleado();
        Tareas.ejecutar(this, () -> {
            Datos d = new Datos();
            d.empleados = ctl.empleados.listar();
            d.ventas = ctl.ventas.listarTodas();
            d.clientes = ctl.clientes.nombresDeClientes();
            return d;
        }, d -> {
            datos = d;
            Map<String, double[]> resumen = new HashMap<>();   // idEmpleado -> {registradas, total}
            for (VentaModel v : d.ventas) {
                if (Validador.estaEn(v.getEstado(), Validador.ANULADA)) continue;
                double[] r = resumen.computeIfAbsent(v.getIdEmpleado(), k -> new double[2]);
                r[0]++;
                r[1] += v.getTotal();
            }
            tabla.cargar(d.empleados, e -> {
                double[] r = resumen.getOrDefault(e.getIdEmpleado(), new double[2]);
                return new Object[]{e.getIdEmpleado(), e.getNombreCompleto(), e.getDni(), e.getTipo(), e.getEstado(),
                        e.getSalario(), e.getBono(), String.valueOf(e.getFechaContratacion()), (int) r[0], r[1]};
            });
            if (idSeleccionado != null) {
                for (int i = 0; i < d.empleados.size(); i++) {
                    if (d.empleados.get(i).getIdEmpleado().equals(idSeleccionado)) {
                        int vista = tabla.convertRowIndexToView(i);
                        if (vista >= 0) tabla.setRowSelectionInterval(vista, vista);
                    }
                }
            }
            mostrarRendimiento();
        });
    }

    private void actualizarBotones() {
        boolean sel = tabla.seleccionado() != null;
        btnEstado.setEnabled(sel);
        btnPago.setEnabled(sel);
    }

    private void mostrarRendimiento() {
        actualizarBotones();
        EmpleadoModel e = tabla.seleccionado();
        if (e == null || datos == null) {
            lblRendimiento.setText("Selecciona un empleado para ver su rendimiento");
            lblDetalle.setText(" ");
            tablaVentas.cargar(new ArrayList<VentaModel>(), v -> new Object[0]);
            return;
        }
        List<VentaModel> suyas = new ArrayList<>();
        int reg = 0;
        int anul = 0;
        double total = 0;
        for (VentaModel v : datos.ventas) {
            if (!v.getIdEmpleado().equals(e.getIdEmpleado())) continue;
            suyas.add(v);
            if (Validador.estaEn(v.getEstado(), Validador.ANULADA)) anul++;
            else {
                reg++;
                total += v.getTotal();
            }
        }
        lblRendimiento.setText(e.getNombreCompleto() + ": " + reg + " ventas registradas · "
                + anul + " anuladas · " + Tema.soles(total) + " vendidos"
                + (reg > 0 ? " · ticket promedio " + Tema.soles(total / reg) : ""));
        String detalle = "Rol " + e.getTipo() + " · Estado " + e.getEstado();
        if (Validador.noVacio(e.getMotivo())) detalle += " · Motivo: " + e.getMotivo();
        if (e.getFechaDespedida() != null) detalle += " · Despedido el " + e.getFechaDespedida();
        lblDetalle.setText(detalle);
        tablaVentas.cargar(suyas, v -> new Object[]{
                String.format("B-%06d", v.getIdVenta()), Fechas.corta(v.getFechaHora()),
                datos.clientes.getOrDefault(v.getIdCliente(), v.getIdCliente()), v.getTotal(), v.getEstado()});
    }

    // ------------------------------------------------------------------ acciones

    private void cambiarEstado() {
        final EmpleadoModel e = tabla.seleccionado();
        if (e == null) return;
        if (e.getIdEmpleado().equals(admin.getIdEmpleado())) {
            Tareas.aviso(this, "No puedes cambiar tu propio estado.");
            return;
        }
        final String[] r = CambiarEstadoDialog.pedir(this, e);
        if (r == null) return;
        if ("DESPEDIDO".equals(r[0])) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "¿Confirmas despedir a " + e.getNombreCompleto() + "?\nSe bloqueará su acceso al sistema.",
                    "Confirmar despedida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }
        Tareas.ejecutar(this, () -> {
            ctl.empleados.cambiarEstado(admin, e.getIdEmpleado(), r[0], r[1]);
            return Boolean.TRUE;
        }, ok -> {
            Tareas.aviso(this, e.getNombreCompleto() + " ahora está " + r[0] + ".");
            recargar();
        });
    }

    private void editarPago() {
        final EmpleadoModel e = tabla.seleccionado();
        if (e == null) return;
        JTextField tfSalario = new JTextField(String.valueOf(e.getSalario()), 10);
        JTextField tfBono = new JTextField(String.valueOf(e.getBono()), 10);
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Salario (S/)"));
        p.add(tfSalario);
        p.add(new JLabel("Bono (S/)"));
        p.add(tfBono);
        int r = JOptionPane.showConfirmDialog(this, p, "Salario y bono · " + e.getNombreCompleto(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        final double salario;
        final double bono;
        try {
            salario = Double.parseDouble(tfSalario.getText().trim().replace(',', '.'));
            bono = Double.parseDouble(tfBono.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            Tareas.aviso(this, "Escribe números válidos (por ejemplo 1500.00).");
            return;
        }
        Tareas.ejecutar(this, () -> {
            ctl.empleados.actualizarSalarioYBono(admin, e.getIdEmpleado(), salario, bono);
            return Boolean.TRUE;
        }, ok -> recargar());
    }

    private void bonosDelMes() {
        EmpleadoModel sel = tabla.seleccionado();
        LocalDate hoy = LocalDate.now();
        JSpinner spAnio = new JSpinner(new SpinnerNumberModel(hoy.getYear(), 2000, 2100, 1));
        JSpinner spMes = new JSpinner(new SpinnerNumberModel(hoy.getMonthValue(), 1, 12, 1));
        ((JSpinner.DefaultEditor) spAnio.getEditor()).getTextField().setColumns(5);
        JCheckBox todos = new JCheckBox("Todos los empleados", sel == null);
        todos.setEnabled(sel != null);
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Año"));
        p.add(spAnio);
        p.add(new JLabel("Mes"));
        p.add(spMes);
        p.add(new JLabel(sel == null ? "" : sel.getNombreCompleto()));
        p.add(todos);
        int r = JOptionPane.showConfirmDialog(this, p, "Bonos del mes", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        final int anio = ((Number) spAnio.getValue()).intValue();
        final int mes = ((Number) spMes.getValue()).intValue();
        final String id = (sel == null || todos.isSelected()) ? null : sel.getIdEmpleado();
        Tareas.ejecutar(this, () -> ctl.ventas.obtenerBonos(id, anio, mes), bonos -> {
            if (bonos.isEmpty()) {
                Tareas.aviso(this, "No hay bonos para " + mes + "/" + anio + ".\n"
                        + "(Si esperabas resultados, revisa que el procedimiento sp_consultar_bonos exista en tu base de datos.)");
                return;
            }
            TablaSimple<BonoModel> t = new TablaSimple<>("Empleado", "N° ventas", "Total ventas", "Bono");
            t.cargar(bonos, b -> new Object[]{b.getEmpleado(), b.getCantidadVentas(), b.getTotalVentas(), b.getBono()});
            t.moneda(2, 3).derecha(1);
            JScrollPane sp = new JScrollPane(t);
            sp.setPreferredSize(new Dimension(520, 240));
            JOptionPane.showMessageDialog(this, sp, "Bonos " + mes + "/" + anio, JOptionPane.PLAIN_MESSAGE);
        });
    }

    private void verBoleta() {
        VentaModel v = tablaVentas.seleccionado();
        if (v == null) return;
        Tareas.ejecutar(this, () -> ctl.ventas.obtenerBoleta(v.getIdVenta()), b -> BoletaDialog.mostrar(this, b));
    }

    private void nuevoEmpleado() {
        boolean ok = FormularioDialog.de(this, "Nuevo empleado", v -> {
                    double salario, bono;
                    try {
                        salario = Double.parseDouble(v.get("salario").replace(',', '.'));
                        bono = Double.parseDouble(v.get("bono").replace(',', '.'));
                    } catch (NumberFormatException ex) {
                        throw new utils.NegocioException("Salario y bono deben ser números.");
                    }
                    ctl.empleados.registrarNuevo(admin, v.get("dni"), v.get("nombre"), v.get("segundo"), v.get("paterno"),
                            v.get("materno"), v.get("telefono"), v.get("correo"), v.get("usuario"), v.get("clave"),
                            v.get("rol"), salario, bono);
                })
                .texto("dni", "DNI")
                .texto("nombre", "Primer nombre")
                .texto("segundo", "Segundo nombre (opcional)")
                .texto("paterno", "Apellido paterno")
                .texto("materno", "Apellido materno (opcional)")
                .texto("telefono", "Teléfono (opcional)")
                .texto("correo", "Correo (opcional)")
                .texto("usuario", "Usuario de acceso")
                .texto("clave", "Contraseña (mín. 6)")
                .combo("rol", "Rol", Validador.TIPOS_EMPLEADO)
                .texto("salario", "Salario (S/)", "1500")
                .texto("bono", "Bono base (S/)", "0")
                .mostrar();
        if (ok) recargar();
    }
}
