package ui.vista;

import models.ClienteModel;
import ui.Controladores;
import ui.Tareas;
import ui.Tema;
import utils.NegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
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

/**
 * Alta de un cliente desde la venta (la usa el vendedor cuando el cliente no existe).
 * Solo recoge los datos: las reglas de validación y el guardado están en ClienteController.registrarNuevo.
 */
public class RegistrarClienteDialog extends JDialog {

    private final Controladores ctl;
    private final JTextField tfDni = new JTextField(12);
    private final JTextField tfNombre = new JTextField(16);
    private final JTextField tfSegundoNombre = new JTextField(16);
    private final JTextField tfApellidoPaterno = new JTextField(16);
    private final JTextField tfApellidoMaterno = new JTextField(16);
    private final JTextField tfTelefono = new JTextField(12);
    private final JTextField tfCorreo = new JTextField(22);
    private final JTextField tfDireccion = new JTextField(22);
    private final JTextField tfDistrito = new JTextField(16);
    private final JTextField tfCodigoPostal = new JTextField(8);
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnGuardar = Tema.botonPrimario("Registrar cliente");
    private final JButton btnCancelar = Tema.botonNeutro("Cancelar");
    private ClienteModel creado;

    /** @param dniSugerido si ya se buscó un DNI sin resultados, se precarga. @return el cliente creado o null si se canceló. */
    public static ClienteModel registrar(Component padre, Controladores ctl, String dniSugerido) {
        Window w = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        RegistrarClienteDialog d = new RegistrarClienteDialog(w, ctl, dniSugerido);
        d.setVisible(true);
        return d.creado;
    }

    private RegistrarClienteDialog(Window padre, Controladores ctl, String dniSugerido) {
        super(padre, "Registrar cliente", Dialog.ModalityType.APPLICATION_MODAL);
        this.ctl = ctl;
        if (dniSugerido != null) tfDni.setText(dniSugerido);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 8, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        c.gridx = 0;
        c.gridy = y++;
        c.gridwidth = 2;
        form.add(Tema.suave("Los campos con * son obligatorios. El código del cliente se genera solo."), c);
        c.gridwidth = 1;
        y = fila(form, c, y, "DNI *", tfDni);
        y = fila(form, c, y, "Primer nombre *", tfNombre);
        y = fila(form, c, y, "Segundo nombre", tfSegundoNombre);
        y = fila(form, c, y, "Apellido paterno *", tfApellidoPaterno);
        y = fila(form, c, y, "Apellido materno", tfApellidoMaterno);
        y = fila(form, c, y, "Teléfono (9 dígitos)", tfTelefono);
        y = fila(form, c, y, "Correo", tfCorreo);
        y = fila(form, c, y, "Dirección", tfDireccion);
        y = fila(form, c, y, "Distrito", tfDistrito);
        y = fila(form, c, y, "Código postal", tfCodigoPostal);
        lblError.setForeground(Tema.PELIGRO);
        c.gridx = 0;
        c.gridy = y;
        c.gridwidth = 2;
        form.add(lblError, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnGuardar);
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        pack();
        setLocationRelativeTo(padre);
    }

    private static int fila(JPanel form, GridBagConstraints c, int y, String etiqueta, JTextField campo) {
        c.gridx = 0;
        c.gridy = y;
        c.weightx = 0;
        form.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(campo, c);
        c.fill = GridBagConstraints.NONE;
        return y + 1;
    }

    private void guardar() {
        lblError.setText(" ");
        final String dni = tfDni.getText();
        final String nombre = tfNombre.getText();
        final String segundo = tfSegundoNombre.getText();
        final String paterno = tfApellidoPaterno.getText();
        final String materno = tfApellidoMaterno.getText();
        final String direccion = tfDireccion.getText();
        final String distrito = tfDistrito.getText();
        final String postal = tfCodigoPostal.getText();
        final String telefono = tfTelefono.getText();
        final String correo = tfCorreo.getText();

        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        Tareas.ejecutar(this,
                () -> ctl.clientes.registrarNuevo(dni, nombre, segundo, paterno, materno, direccion, distrito,
                        postal, telefono, correo),
                cliente -> {
                    creado = cliente;
                    dispose();
                },
                err -> {
                    btnGuardar.setEnabled(true);
                    btnCancelar.setEnabled(true);
                    if (err instanceof NegocioException) {
                        lblError.setText("<html>" + err.getMessage().replace("&", "&amp;").replace("<", "&lt;") + "</html>");
                        pack();
                    } else {
                        Tareas.mostrarError(this, err);
                    }
                });
    }
}
