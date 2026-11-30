package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Enumeration;
import java.util.Locale;

/** Colores, fuentes y fábricas de componentes para que todas las pantallas se vean iguales. */
public final class Tema {

    public static final Color FONDO = new Color(0xF4F4F5);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color OSCURO = new Color(0x111111);
    public static final Color ACENTO = new Color(0xD7263D);
    public static final Color EXITO = new Color(0x15803D);
    public static final Color AVISO = new Color(0xB45309);
    public static final Color PELIGRO = new Color(0xB91C1C);
    public static final Color NEUTRO = new Color(0x3F3F46);
    public static final Color TEXTO = new Color(0x18181B);
    public static final Color TEXTO_SUAVE = new Color(0x71717A);
    public static final Color BORDE = new Color(0xE4E4E7);

    public static final int TAM = 13;

    private Tema() { }

    /** Llamar una vez, dentro del EDT, antes de crear ventanas. */
    public static void instalar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignorado) {
            // se queda con el aspecto por defecto
        }
        UIManager.put("control", FONDO);
        UIManager.put("nimbusBase", new Color(0x52525B));
        UIManager.put("nimbusSelectionBackground", ACENTO);
        UIManager.put("nimbusFocus", ACENTO);
        UIManager.put("Table.alternateRowColor", new Color(0xFAFAFA));
        UIManager.put("Table.showGrid", Boolean.FALSE);

        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object k = claves.nextElement();
            Object v = UIManager.get(k);
            if (v instanceof FontUIResource) {
                Font f = (FontUIResource) v;
                UIManager.put(k, new FontUIResource(f.deriveFont((float) TAM)));
            }
        }
    }

    public static Font fuente(int estilo, float tam) {
        return new Font(Font.SANS_SERIF, estilo, Math.round(tam));
    }

    public static String soles(double v) {
        return String.format(Locale.ROOT, "S/ %.2f", v);
    }

    public static Color colorEstado(String estado) {
        if (estado == null) return TEXTO;
        switch (estado.toUpperCase(Locale.ROOT)) {
            case "ACTIVO":
            case "REGISTRADA":
            case "RESUELTO":
                return EXITO;
            case "SUSPENDIDO":
            case "PENDIENTE":
            case "EN_PROCESO":
                return AVISO;
            case "DESPEDIDO":
            case "ANULADA":
            case "RECHAZADO":
            case "ALTA":
                return PELIGRO;
            case "MEDIA":
                return AVISO;
            default:
                return TEXTO;
        }
    }

    // ------------------------------------------------------------------ componentes

    /** Botón redondeado que se pinta igual en cualquier Look & Feel. */
    public static class Boton extends JButton {
        private final Color base;
        private boolean encima;

        public Boton(String texto, Color base) {
            super(texto);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(fuente(Font.BOLD, TAM));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { encima = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { encima = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            Dimension d = new Dimension(fm.stringWidth(getText()) + 34, fm.getHeight() + 18);
            return d;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color c;
            if (!isEnabled()) c = new Color(0xD4D4D8);
            else if (getModel().isPressed()) c = base.darker().darker();
            else if (encima) c = base.darker();
            else c = base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(isEnabled() ? getForeground() : new Color(0x71717A));
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    public static JButton boton(String texto, Color color) {
        return new Boton(texto, color);
    }

    public static JButton botonPrimario(String texto) {
        return new Boton(texto, ACENTO);
    }

    public static JButton botonNeutro(String texto) {
        return new Boton(texto, NEUTRO);
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(Font.BOLD, 20));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(Font.BOLD, 14));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel suave(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    public static Border margen(int v, int h) {
        return BorderFactory.createEmptyBorder(v, h, v, h);
    }

    public static Border tarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static JPanel panelTarjeta() {
        JPanel p = new JPanel();
        p.setBackground(SUPERFICIE);
        p.setBorder(tarjeta());
        return p;
    }

    public static void estilizarTabla(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(0xFEE2E2));
        t.setSelectionForeground(TEXTO);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setFont(fuente(Font.BOLD, TAM));
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 32));
    }

    /** Barra oscura superior con la marca a la izquierda y los controles de sesión a la derecha. */
    public static JPanel cabecera(String usuarioTexto, JButton cerrarSesion) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(OSCURO);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel marca = new JLabel("NON CONFORMIST");
        marca.setForeground(Color.WHITE);
        marca.setFont(fuente(Font.BOLD, 18));
        barra.add(marca, BorderLayout.WEST);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setOpaque(false);
        JLabel lbl = new JLabel(usuarioTexto, SwingConstants.RIGHT);
        lbl.setForeground(new Color(0xE4E4E7));
        derecha.add(lbl);
        derecha.add(cerrarSesion);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    public static void fijarAltura(JComponent c, int alto) {
        Dimension d = c.getPreferredSize();
        c.setPreferredSize(new Dimension(d.width, alto));
    }
}
