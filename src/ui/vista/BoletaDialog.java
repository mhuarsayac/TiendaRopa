package ui.vista;

import ui.Tema;
import models.Boleta;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.print.PrinterException;

/** Muestra la boleta (resumen de la venta) con su estado: REGISTRADA / ANULADA. */
public class BoletaDialog extends JDialog {

    public static void mostrar(Component padre, Boleta boleta) {
        Window w = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        new BoletaDialog(w, boleta).setVisible(true);
    }

    private BoletaDialog(Window padre, Boleta b) {
        super(padre, "Boleta " + b.getNumero(), Dialog.ModalityType.APPLICATION_MODAL);

        JLabel estado = new JLabel("●  " + b.getEstado(), SwingConstants.CENTER);
        estado.setOpaque(true);
        estado.setForeground(Color.WHITE);
        estado.setBackground(Tema.colorEstado(b.getEstado()));
        estado.setFont(Tema.fuente(Font.BOLD, 14));
        estado.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        final JTextArea texto = new JTextArea(b.aTexto());
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        texto.setCaretPosition(0);

        JButton imprimir = Tema.botonNeutro("Imprimir");
        imprimir.addActionListener(e -> {
            try {
                texto.print();
            } catch (PrinterException | RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir: " + ex.getMessage(), "Impresión", JOptionPane.WARNING_MESSAGE);
            }
        });
        JButton cerrar = Tema.botonPrimario("Cerrar");
        cerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        botones.add(imprimir);
        botones.add(cerrar);

        setLayout(new BorderLayout());
        add(estado, BorderLayout.NORTH);
        add(new JScrollPane(texto), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(cerrar);
        setSize(560, 640);
        setLocationRelativeTo(padre);
    }
}
