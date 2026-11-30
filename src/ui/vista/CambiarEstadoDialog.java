package ui.vista;

import models.EmpleadoModel;
import ui.Tema;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/** Pide el nuevo estado de un empleado y, si corresponde, el motivo (obligatorio al suspender o despedir). */
public class CambiarEstadoDialog extends JDialog {

    private static final int MAX_MOTIVO = 200;

    private final JComboBox<String> cbEstado;
    private final JTextArea txtMotivo = new JTextArea(4, 28);
    private final JLabel lblHint = Tema.suave(" ");
    private final JLabel lblError = new JLabel(" ");
    private String[] resultado;

    /** @return {nuevoEstado, motivo} o null si se canceló. */
    public static String[] pedir(Component padre, EmpleadoModel e) {
        Window w = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        CambiarEstadoDialog d = new CambiarEstadoDialog(w, e);
        d.setVisible(true);
        return d.resultado;
    }

    private CambiarEstadoDialog(Window padre, EmpleadoModel e) {
        super(padre, "Cambiar estado", Dialog.ModalityType.APPLICATION_MODAL);

        List<String> opciones = new ArrayList<>();
        for (String s : Validador.ESTADOS_EMPLEADO) {
            if (!s.equalsIgnoreCase(e.getEstado())) opciones.add(s);
        }
        cbEstado = new JComboBox<>(opciones.toArray(new String[0]));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        c.gridy = y++;
        form.add(Tema.subtitulo(e.getNombreCompleto() + " · " + e.getIdEmpleado()), c);
        c.gridy = y++;
        form.add(Tema.suave("Estado actual: " + e.getEstado()), c);
        c.gridy = y++;
        c.insets = new Insets(14, 0, 4, 0);
        form.add(new JLabel("Nuevo estado"), c);
        c.gridy = y++;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(cbEstado, c);
        c.gridy = y++;
        c.insets = new Insets(6, 0, 0, 0);
        form.add(lblHint, c);
        c.gridy = y++;
        c.insets = new Insets(12, 0, 4, 0);
        form.add(new JLabel("Motivo"), c);
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        c.gridy = y++;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(new JScrollPane(txtMotivo), c);
        lblError.setForeground(Tema.PELIGRO);
        c.gridy = y++;
        c.insets = new Insets(6, 0, 0, 0);
        form.add(lblError, c);

        JButton guardar = Tema.botonPrimario("Guardar");
        JButton cancelar = Tema.botonNeutro("Cancelar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botones.add(cancelar);
        botones.add(guardar);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        cbEstado.addActionListener(ev -> actualizarHint());
        cancelar.addActionListener(ev -> dispose());
        guardar.addActionListener(ev -> guardar());
        actualizarHint();
        pack();
        setLocationRelativeTo(padre);
    }

    private void actualizarHint() {
        String estado = (String) cbEstado.getSelectedItem();
        boolean requiereMotivo = !"ACTIVO".equals(estado);
        txtMotivo.setEnabled(requiereMotivo);
        if (!requiereMotivo) txtMotivo.setText("");
        if ("ACTIVO".equals(estado)) lblHint.setText("Recupera el acceso al sistema.");
        else if ("SUSPENDIDO".equals(estado)) lblHint.setText("Bloquea su acceso hasta que lo reactives. Motivo obligatorio.");
        else lblHint.setText("Se registra hoy como fecha de despedida y se bloquea el acceso. Motivo obligatorio.");
        lblError.setText(" ");
    }

    private void guardar() {
        String estado = (String) cbEstado.getSelectedItem();
        String motivo = txtMotivo.getText().trim();
        if (!"ACTIVO".equals(estado)) {
            if (motivo.isEmpty()) {
                lblError.setText("Escribe el motivo.");
                return;
            }
            if (motivo.length() > MAX_MOTIVO) {
                lblError.setText("El motivo no puede superar " + MAX_MOTIVO + " caracteres (tiene " + motivo.length() + ").");
                return;
            }
        }
        resultado = new String[]{estado, motivo};
        dispose();
    }
}
