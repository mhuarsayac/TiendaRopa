package ui.vista;

import models.CategoriaModel;
import models.EmpleadoModel;
import net.sf.jasperreports.engine.JasperPrint;
import ui.Controladores;
import ui.Tareas;
import ui.Tema;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Menú de reportes JasperReports.
 *  - Reporte 1 (base de datos): ventas del periodo -> ReportController -> ReporteService -> JasperFillManager(Connection).
 *  - Reporte 2 (colección Java): desempeño de productos -> ReportController -> List<Modelo> -> JRBeanCollectionDataSource.
 * El vendedor solo ve el reporte 1 y el Controller lo limita a sus propias ventas.
 */
public class PanelReportes extends JPanel implements Recargable {

    private final Controladores ctl;
    private final EmpleadoModel actor;
    private final boolean admin;
    private final JSpinner spDesde = fecha(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spHasta = fecha(LocalDate.now());
    private final JComboBox<String> cbCategoria = new JComboBox<>();
    private final List<Integer> idsCategoria = new ArrayList<>();

    public PanelReportes(Controladores ctl, EmpleadoModel actor) {
        this.ctl = ctl;
        this.actor = actor;
        this.admin = Validador.esAdministrador(actor.getTipo());
        setLayout(new BorderLayout());
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        // ---- Reporte 1: desde la base de datos
        JButton btn1 = Tema.botonPrimario("Generar reporte desde BD");
        btn1.addActionListener(e -> generarVentas());
        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        f1.setOpaque(false);
        f1.add(new JLabel("Desde:"));
        f1.add(spDesde);
        f1.add(new JLabel("Hasta:"));
        f1.add(spHasta);
        f1.add(btn1);
        col.add(tarjeta("Reporte 1 · Ventas del periodo (consulta a la base de datos)",
                admin ? "Todas las ventas con subtotales por vendedor. Se llena con JasperFillManager usando la conexión JDBC."
                      : "Tus ventas del periodo con subtotales. Se llena con JasperFillManager usando la conexión JDBC.", f1));

        // ---- Reporte 2: desde una colección
        if (admin) {
            col.add(Box.createVerticalStrut(14));
            JButton btn2 = Tema.botonPrimario("Generar reporte desde colección");
            btn2.addActionListener(e -> generarDesempeno());
            JPanel f2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            f2.setOpaque(false);
            f2.add(new JLabel("Categoría:"));
            f2.add(cbCategoria);
            f2.add(btn2);
            col.add(tarjeta("Reporte 2 · Desempeño de productos (colección Java)",
                    "El Controller arma una List de modelos y Jasper la lee con JRBeanCollectionDataSource (sin conexión a la BD).", f2));
        }
        add(col, BorderLayout.NORTH);
        recargar();
    }

    private static JSpinner fecha(LocalDate d) {
        JSpinner sp = new JSpinner(new SpinnerDateModel(
                Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant()), null, null, java.util.Calendar.DAY_OF_MONTH));
        sp.setEditor(new JSpinner.DateEditor(sp, "yyyy-MM-dd"));
        return sp;
    }

    private static LocalDate valor(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static JPanel tarjeta(String titulo, String detalle, JPanel controles) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(java.awt.Color.WHITE);
        p.setBorder(Tema.tarjeta());
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(Tema.subtitulo(titulo), BorderLayout.NORTH);
        arriba.add(Tema.suave(detalle), BorderLayout.CENTER);
        p.add(arriba, BorderLayout.NORTH);
        p.add(controles, BorderLayout.CENTER);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 120));
        return p;
    }

    private void generarVentas() {
        final LocalDate d = valor(spDesde), h = valor(spHasta);
        Tareas.ejecutar(this, () -> ctl.reportes.reporteVentasDesdeBD(actor, d, h),
                print -> abrir("Reporte de ventas (BD)", print));
    }

    private void generarDesempeno() {
        int i = cbCategoria.getSelectedIndex();
        final Integer id = i <= 0 || i > idsCategoria.size() ? null : idsCategoria.get(i - 1);
        final String nombre = i <= 0 ? "Todas" : (String) cbCategoria.getSelectedItem();
        Tareas.ejecutar(this, () -> ctl.reportes.reporteDesempenoDesdeColeccion(actor, id, nombre),
                print -> abrir("Desempeño de productos (colección)", print));
    }

    private void abrir(String titulo, JasperPrint print) {
        new VisorReporteDialog(SwingUtilities.getWindowAncestor(this), ctl, titulo, print).setVisible(true);
    }

    @Override
    public void recargar() {
        if (!admin) return;
        Tareas.ejecutar(this, () -> ctl.categorias.listar(), lista -> {
            cbCategoria.removeAllItems();
            idsCategoria.clear();
            cbCategoria.addItem("Todas");
            for (CategoriaModel c : lista) {
                idsCategoria.add(c.getIdCategoria());
                cbCategoria.addItem(c.getNombre());
            }
        });
    }
}
