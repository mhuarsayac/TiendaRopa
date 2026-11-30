package ui.vista;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Busca la foto de un producto en la carpeta "imagenes" (junto a donde ejecutas el programa) con el nombre
 * del código: imagenes/POL-001.png (también .jpg, .jpeg, .gif). Si no existe, dibuja una imagen por defecto.
 */
public final class ImagenesProducto {

    public static File carpeta = new File("imagenes");
    private static final String[] EXTENSIONES = {"png", "jpg", "jpeg", "gif"};
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private ImagenesProducto() { }

    public static File archivoDe(String codigo) {
        if (codigo == null) return null;
        String[] bases = {codigo, codigo.toUpperCase(), codigo.toLowerCase()};
        for (String base : bases) {
            for (String ext : EXTENSIONES) {
                File f = new File(carpeta, base + "." + ext);
                if (f.isFile()) return f;
            }
        }
        return null;
    }

    public static ImageIcon para(String codigo, int ancho, int alto) {
        String clave = codigo + "|" + ancho + "x" + alto;
        ImageIcon cacheada = CACHE.get(clave);
        if (cacheada != null) return cacheada;

        ImageIcon icono = null;
        File f = archivoDe(codigo);
        if (f != null) {
            try {
                BufferedImage original = ImageIO.read(f);
                if (original != null) icono = new ImageIcon(ajustar(original, ancho, alto));
            } catch (Exception ignorado) {
                // cae a la imagen por defecto
            }
        }
        if (icono == null) icono = new ImageIcon(porDefecto(ancho, alto));
        CACHE.put(clave, icono);
        return icono;
    }

    private static BufferedImage ajustar(BufferedImage src, int ancho, int alto) {
        double esc = Math.min((double) ancho / src.getWidth(), (double) alto / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * esc));
        int h = Math.max(1, (int) Math.round(src.getHeight() * esc));
        BufferedImage out = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src.getScaledInstance(w, h, Image.SCALE_SMOOTH), (ancho - w) / 2, (alto - h) / 2, null);
        g.dispose();
        return out;
    }

    private static BufferedImage porDefecto(int ancho, int alto) {
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0xF4F4F5));
        g.fillRoundRect(0, 0, ancho, alto, 16, 16);
        g.setColor(new Color(0xE4E4E7));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(0, 0, ancho - 1, alto - 1, 16, 16);

        // silueta de polera, proporcional al tamaño
        double u = Math.min(ancho, alto) / 100.0;
        int cx = ancho / 2;
        int cy = (int) (alto * 0.42);
        int[] xs = {-30, -12, -6, 6, 12, 30, 42, 32, 24, 24, -24, -24, -32, -42};
        int[] ys = {-28, -28, -22, -22, -28, -28, -8, 0, -6, 34, 34, -6, 0, -8};
        Polygon p = new Polygon();
        for (int i = 0; i < xs.length; i++) p.addPoint(cx + (int) (xs[i] * u), cy + (int) (ys[i] * u));
        g.setColor(new Color(0xD4D4D8));
        g.fillPolygon(p);

        g.setColor(new Color(0x71717A));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, (int) (9 * u))));
        FontMetrics fm = g.getFontMetrics();
        String texto = "SIN IMAGEN";
        g.drawString(texto, (ancho - fm.stringWidth(texto)) / 2, (int) (alto * 0.88));
        g.dispose();
        return img;
    }
}
