package ui.vista;

import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;
import ui.Controladores;
import ui.Tareas;
import ui.Tema;
import utils.NegocioException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;

/** Visualiza un JasperPrint dentro de la aplicación (JRViewer) y permite exportarlo a PDF vía ReportController. */
public class VisorReporteDialog extends JDialog {

    public VisorReporteDialog(Window padre, Controladores ctl, String titulo, JasperPrint print) {
        super(padre, titulo, ModalityType.APPLICATION_MODAL);
        JButton btnPdf = Tema.botonPrimario("Exportar a PDF…");
        btnPdf.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
            fc.setSelectedFile(new File("reporte.pdf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File destino = fc.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".pdf")) destino = new File(destino.getPath() + ".pdf");
            final File f = destino;
            Tareas.ejecutar(this, () -> {
                try {
                    ctl.reportes.exportarPdf(print, f);
                } catch (NegocioException ex) {
                    throw ex;
                }
                return f;
            }, ok -> Tareas.aviso(this, "PDF guardado en:\n" + ok.getAbsolutePath()));
        });
        JButton cerrar = Tema.botonNeutro("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        barra.add(btnPdf);
        barra.add(cerrar);

        setLayout(new BorderLayout());
        add(new JRViewer(print), BorderLayout.CENTER);
        add(barra, BorderLayout.SOUTH);
        setSize(new Dimension(980, 740));
        setLocationRelativeTo(padre);
    }
}
