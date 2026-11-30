package ui.vista;

import models.EmpleadoModel;
import models.VentaModel;
import ui.Tareas;
import ui.Tema;
import utils.Fechas;
import ui.Controladores;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Historial de las ventas del propio vendedor, con su estado y acceso a cada boleta. */
public class PanelMisVentas extends JPanel {

    private static class Datos {
        List<VentaModel> ventas;
        Map<String, String> clientes;
    }

    private final Controladores ctl;
    private final EmpleadoModel vendedor;
    private final TablaSimple<VentaModel> tabla = new TablaSimple<>("N° boleta", "Fecha", "Cliente", "Total", "Estado");
    private final JLabel lblHoyCant = valor();
    private final JLabel lblHoyTotal = valor();
    private final JLabel lblRegistradas = valor();
    private final JLabel lblAnuladas = valor();
    private final JButton btnVer = Tema.botonNeutro("Ver boleta");
    private Map<String, String> nombresClientes;

    public PanelMisVentas(Controladores ctl, EmpleadoModel vendedor) {
        this.ctl = ctl;
        this.vendedor = vendedor;
        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 12, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Ventas de hoy", lblHoyCant));
        tarjetas.add(tarjeta("Total de hoy", lblHoyTotal));
        tarjetas.add(tarjeta("Boletas registradas", lblRegistradas));
        tarjetas.add(tarjeta("Boletas anuladas", lblAnuladas));

        JButton btnActualizar = Tema.botonNeutro("Actualizar");
        btnActualizar.addActionListener(e -> recargar());
        btnVer.addActionListener(e -> verBoleta());
        btnVer.setEnabled(false);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnVer);
        acciones.add(btnActualizar);

        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);
        norte.add(tarjetas, BorderLayout.NORTH);
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setOpaque(false);
        titulo.add(Tema.subtitulo("Mis ventas"), BorderLayout.WEST);
        titulo.add(acciones, BorderLayout.EAST);
        norte.add(titulo, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        tabla.ancho(0, 90).ancho(1, 140).ancho(2, 240).ancho(3, 100).ancho(4, 100);
        tabla.moneda(3).estado(4);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> btnVer.setEnabled(tabla.seleccionado() != null));
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verBoleta();
            }
        });
        recargar();
    }

    private static JLabel valor() {
        JLabel l = new JLabel("—");
        l.setFont(Tema.fuente(Font.BOLD, 22));
        return l;
    }

    private static JPanel tarjeta(String titulo, JLabel valor) {
        JPanel p = Tema.panelTarjeta();
        p.setLayout(new BorderLayout(0, 4));
        p.add(Tema.suave(titulo), BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    public void recargar() {
        Tareas.ejecutar(this, () -> {
            Datos d = new Datos();
            d.ventas = ctl.ventas.listarVentasDeEmpleado(vendedor.getIdEmpleado());
            d.clientes = ctl.clientes.nombresDeClientes();
            return d;
        }, d -> {
            nombresClientes = d.clientes;
            tabla.cargar(d.ventas, v -> new Object[]{
                    String.format("B-%06d", v.getIdVenta()), Fechas.corta(v.getFechaHora()),
                    nombresClientes.getOrDefault(v.getIdCliente(), v.getIdCliente()), v.getTotal(), v.getEstado()});
            int hoyCant = 0;
            double hoyTotal = 0;
            int reg = 0;
            int anul = 0;
            LocalDate hoy = LocalDate.now();
            for (VentaModel v : d.ventas) {
                boolean anulada = Validador.estaEn(v.getEstado(), Validador.ANULADA);
                if (anulada) anul++;
                else reg++;
                LocalDateTime f = Fechas.parsear(v.getFechaHora());
                if (!anulada && f != null && f.toLocalDate().equals(hoy)) {
                    hoyCant++;
                    hoyTotal += v.getTotal();
                }
            }
            lblHoyCant.setText(String.valueOf(hoyCant));
            lblHoyTotal.setText(Tema.soles(hoyTotal));
            lblRegistradas.setText(String.valueOf(reg));
            lblAnuladas.setText(String.valueOf(anul));
        });
    }

    private void verBoleta() {
        VentaModel v = tabla.seleccionado();
        if (v == null) return;
        Tareas.ejecutar(this, () -> ctl.ventas.obtenerBoleta(v.getIdVenta()),
                b -> BoletaDialog.mostrar(this, b));
    }
}
