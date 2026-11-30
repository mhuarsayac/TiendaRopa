package ui.vista;

import ui.App;
import ui.Tareas;
import ui.Tema;
import ui.Controladores;
import utils.NegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** Pantalla de inicio de sesión. Valida con LoginController y redirige según el rol. */
public class LoginFrame extends JFrame {

    private final Controladores ctl;
    private final JTextField tfUsuario = new JTextField();
    private final JPasswordField pfClave = new JPasswordField();
    private final JButton btnIngresar = Tema.botonPrimario("Ingresar");
    private final JLabel lblBd = new JLabel();
    private final JButton btnReintentar = new JButton("Reintentar");
    private final JPanel panelAlerta = new JPanel(new java.awt.BorderLayout());
    private final JLabel lblAlerta = new JLabel();
    private boolean bdLista;
    private boolean procesando;

    public LoginFrame(Controladores ctl) {
        super("Non Conformist — Iniciar sesión");
        this.ctl = ctl;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.add(panelMarca());
        raiz.add(panelFormulario());
        setContentPane(raiz);
        getRootPane().setDefaultButton(btnIngresar);
        setSize(840, 500);
        setResizable(false);
        setLocationRelativeTo(null);

        btnIngresar.addActionListener(e -> ingresar());
        btnReintentar.addActionListener(e -> verificarBd());
        verificarBd();
    }

    private JPanel panelMarca() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.OSCURO);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;

        JLabel marca = new JLabel("NON");
        marca.setFont(Tema.fuente(Font.BOLD, 46));
        marca.setForeground(Color.WHITE);
        JLabel marca2 = new JLabel("CONFORMIST");
        marca2.setFont(Tema.fuente(Font.BOLD, 46));
        marca2.setForeground(Color.WHITE);
        JPanel linea = new JPanel();
        linea.setBackground(Tema.ACENTO);
        linea.setPreferredSize(new Dimension(70, 5));
        JLabel lema = new JLabel("Sistema de ventas e inventario");
        lema.setFont(Tema.fuente(Font.PLAIN, 15));
        lema.setForeground(new Color(0xA1A1AA));

        c.gridy = 0;
        p.add(marca, c);
        c.gridy = 1;
        p.add(marca2, c);
        c.gridy = 2;
        c.insets = new Insets(14, 0, 14, 0);
        p.add(linea, c);
        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(lema, c);
        return p;
    }

    private JPanel panelFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(30, 44, 30, 44));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;

        JLabel titulo = Tema.titulo("Iniciar sesión");
        JLabel sub = Tema.suave("Ingresa con tu usuario de empleado");

        tfUsuario.setPreferredSize(new Dimension(260, 34));
        pfClave.setPreferredSize(new Dimension(260, 34));
        pfClave.setEchoChar('•');
        JCheckBox mostrar = new JCheckBox("Mostrar contraseña");
        mostrar.setOpaque(false);
        mostrar.addActionListener(e -> pfClave.setEchoChar(mostrar.isSelected() ? (char) 0 : '•'));

        panelAlerta.setBackground(new Color(0xFEF2F2));
        panelAlerta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xFCA5A5)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        lblAlerta.setForeground(Tema.PELIGRO);
        panelAlerta.add(lblAlerta);
        panelAlerta.setVisible(false);

        btnIngresar.setPreferredSize(new Dimension(260, 42));

        lblBd.setFont(Tema.fuente(Font.PLAIN, 12));
        btnReintentar.setBorderPainted(false);
        btnReintentar.setContentAreaFilled(false);
        btnReintentar.setForeground(Tema.ACENTO);
        btnReintentar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReintentar.setVisible(false);
        JPanel estadoBd = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        estadoBd.setOpaque(false);
        estadoBd.add(lblBd);
        estadoBd.add(btnReintentar);

        int y = 0;
        c.gridy = y++;
        p.add(titulo, c);
        c.gridy = y++;
        p.add(sub, c);
        c.gridy = y++;
        c.insets = new Insets(22, 0, 4, 0);
        p.add(new JLabel("Usuario"), c);
        c.gridy = y++;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(tfUsuario, c);
        c.gridy = y++;
        c.insets = new Insets(12, 0, 4, 0);
        p.add(new JLabel("Contraseña"), c);
        c.gridy = y++;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(pfClave, c);
        c.gridy = y++;
        c.insets = new Insets(4, 0, 0, 0);
        p.add(mostrar, c);
        c.gridy = y++;
        c.insets = new Insets(10, 0, 0, 0);
        p.add(panelAlerta, c);
        c.gridy = y++;
        c.insets = new Insets(14, 0, 0, 0);
        p.add(btnIngresar, c);
        c.gridy = y++;
        c.insets = new Insets(16, 0, 0, 0);
        p.add(estadoBd, c);
        return p;
    }

    private void verificarBd() {
        bdLista = false;
        btnReintentar.setVisible(false);
        lblBd.setForeground(Tema.TEXTO_SUAVE);
        lblBd.setText("● Conectando con la base de datos…");
        actualizarControles();
        Tareas.ejecutar(this, ctl.login::baseDeDatosDisponible,
                ok -> mostrarEstadoBd(Boolean.TRUE.equals(ok)),
                err -> mostrarEstadoBd(false));
    }

    private void mostrarEstadoBd(boolean ok) {
        bdLista = ok;
        if (ok) {
            lblBd.setForeground(Tema.EXITO);
            lblBd.setText("● Base de datos conectada");
            btnReintentar.setVisible(false);
        } else {
            lblBd.setForeground(Tema.PELIGRO);
            lblBd.setText("● Sin conexión con la base de datos");
            lblBd.setToolTipText("Revisa que MySQL esté encendido, los datos de DatabaseConnector y que mysql-connector-j esté en las librerías.");
            btnReintentar.setVisible(true);
        }
        actualizarControles();
    }

    private void actualizarControles() {
        btnIngresar.setEnabled(bdLista && !procesando);
        tfUsuario.setEnabled(!procesando);
        pfClave.setEnabled(!procesando);
    }

    private void mostrarAlerta(String mensaje) {
        lblAlerta.setText("<html><body style='width:240px'>" + mensaje.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>");
        panelAlerta.setVisible(true);
        panelAlerta.revalidate();
    }

    private void ingresar() {
        if (procesando || !bdLista) return;
        final String usuario = tfUsuario.getText();
        final String clave = new String(pfClave.getPassword());
        if (usuario.trim().isEmpty() || clave.isEmpty()) {
            mostrarAlerta("Ingresa tu usuario y tu contraseña.");
            return;
        }
        panelAlerta.setVisible(false);
        procesando = true;
        btnIngresar.setText("Verificando…");
        actualizarControles();
        Tareas.ejecutar(this, () -> ctl.login.autenticar(usuario, clave),
                empleado -> {
                    procesando = false;
                    btnIngresar.setText("Ingresar");
                    dispose();
                    App.abrirPanel(ctl, empleado);
                },
                err -> {
                    procesando = false;
                    btnIngresar.setText("Ingresar");
                    actualizarControles();
                    if (err instanceof NegocioException) {
                        // credenciales o estado de la cuenta rechazados por LoginController
                        pfClave.setText("");
                        mostrarAlerta(err.getMessage());
                        pfClave.requestFocusInWindow();
                    } else {
                        Tareas.mostrarError(this, err);
                    }
                });
    }
}
