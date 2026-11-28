package views;

import dao.impl.UsuarioDAOImpl;
import models.UsuarioModel;

import javax.swing.*;
import java.util.List;

public class LoginView extends JFrame {
    private JTextField tfUsuario;
    private JPanel panelPrincipal;
    private JPasswordField pfContraseña;
    private JButton iniciarSesion;
    private JButton registrarse;

    public LoginView() {
        setContentPane(panelPrincipal);
        setTitle("Inicio de sesion");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        iniciarSesion.addActionListener(e -> {
            System.out.println("Clic detectado");
            String usuarioIngresado = tfUsuario.getText().trim();
            String passwordIngresada = new String(pfContraseña.getPassword());

            if (usuarioIngresado.isEmpty() || passwordIngresada.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ingresa tu usuario y contraseña.",
                        "Campos vacíos",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            UsuarioDAOImpl usuarioDAO = new UsuarioDAOImpl();
            List<UsuarioModel> usuarios = usuarioDAO.listarTodos();

            boolean autenticado = false;
            if (usuarios != null) {
                for (UsuarioModel u : usuarios) {
                    if (u.getUsuario() != null && u.getContrasena() != null
                            && u.getUsuario().equals(usuarioIngresado)
                            && u.getContrasena().equals(passwordIngresada)) {
                        autenticado = true;
                        break;
                    }
                }
            }

            if (autenticado) {
                JOptionPane.showMessageDialog(this, "¡Bienvenido, " + usuarioIngresado + "!");
                // Aquí puedes abrir tu ventana principal (ej. MainView) y cerrar el login:
                // new MainView().setVisible(true);
                // this.dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Usuario o contraseña incorrectos.",
                        "Error de acceso",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginView());
    }
}