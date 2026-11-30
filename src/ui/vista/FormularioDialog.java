package ui.vista;

import ui.Tareas;
import ui.Tema;
import utils.NegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulario modal reutilizable (texto, área, lista). No contiene reglas de negocio: al guardar llama a una
 * {@link Accion} que invoca al Controller; si éste lanza NegocioException el mensaje se muestra en el formulario.
 */
public class FormularioDialog extends JDialog {

    @FunctionalInterface
    public interface Accion {
        void ejecutar(Map<String, String> valores) throws Exception;
    }

    private final Map<String, JComponent> campos = new LinkedHashMap<>();
    private final JLabel lblError = new JLabel(" ");
    private final Accion accion;
    private boolean guardado;
    private int fila;
    private final JPanel form = new JPanel(new GridBagLayout());

    private FormularioDialog(Window padre, String titulo, Accion accion) {
        super(padre, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        this.accion = accion;
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 18));
        lblError.setForeground(Tema.PELIGRO);
    }

    /** Constructor fluido: {@code Formulario.de(padre, "Título", accion).texto("dni","DNI").combo(...).mostrar()}. */
    public static FormularioDialog de(Component padre, String titulo, Accion accion) {
        return new FormularioDialog(padre == null ? null : SwingUtilities.getWindowAncestor(padre), titulo, accion);
    }

    public FormularioDialog texto(String clave, String etiqueta) { return texto(clave, etiqueta, ""); }

    public FormularioDialog texto(String clave, String etiqueta, String inicial) {
        JTextField t = new JTextField(inicial == null ? "" : inicial, 24);
        return agregar(clave, etiqueta, t);
    }

    public FormularioDialog area(String clave, String etiqueta) {
        JTextArea a = new JTextArea(4, 24);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return agregar(clave, etiqueta, a);
    }

    public FormularioDialog combo(String clave, String etiqueta, String... opciones) {
        return agregar(clave, etiqueta, new JComboBox<>(opciones));
    }

    private FormularioDialog agregar(String clave, String etiqueta, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = fila;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 0, 4, 10);
        form.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(c instanceof JTextArea ? new JScrollPane(c) : c, g);
        campos.put(clave, c);
        fila++;
        return this;
    }

    /** Muestra el formulario; devuelve true si se guardó. */
    public boolean mostrar() {
        JButton ok = Tema.botonPrimario("Guardar");
        JButton cancelar = Tema.botonNeutro("Cancelar");
        ok.addActionListener(e -> guardar(ok));
        cancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(ok);
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBorder(BorderFactory.createEmptyBorder(0, 18, 12, 18));
        pie.add(lblError, BorderLayout.NORTH);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        botones.add(cancelar);
        botones.add(ok);
        pie.add(botones, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return guardado;
    }

    private void guardar(JButton ok) {
        Map<String, String> v = new LinkedHashMap<>();
        for (Map.Entry<String, JComponent> e : campos.entrySet()) {
            JComponent c = e.getValue();
            String valor = c instanceof JTextField ? ((JTextField) c).getText()
                    : c instanceof JTextArea ? ((JTextArea) c).getText()
                    : String.valueOf(((JComboBox<?>) c).getSelectedItem());
            v.put(e.getKey(), valor == null ? "" : valor.trim());
        }
        lblError.setText(" ");
        ok.setEnabled(false);
        Tareas.ejecutar(this, () -> {
            accion.ejecutar(v);
            return Boolean.TRUE;
        }, r -> {
            guardado = true;
            dispose();
        }, err -> {
            ok.setEnabled(true);
            if (err instanceof NegocioException) {
                lblError.setText("<html>" + err.getMessage() + "</html>");
                pack();
            } else {
                Tareas.mostrarError(this, err);
            }
        });
    }
}
