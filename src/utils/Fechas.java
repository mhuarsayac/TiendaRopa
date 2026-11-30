package utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Utilidades de fecha. Tus modelos guardan la fecha como String ("yyyy-MM-dd HH:mm:ss"). */
public final class Fechas {
    private static final DateTimeFormatter BD = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter VISTA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Fechas() { }

    public static String ahora() {
        return LocalDateTime.now().format(BD);
    }

    /** Lee "2026-11-28 20:15:00", "2026-11-28 20:15:00.0", "2026-11-28T20:15:00" o "2026-11-28". */
    public static LocalDateTime parsear(String texto) {
        if (texto == null) return null;
        String t = texto.trim().replace('T', ' ');
        if (t.length() == 10) t += " 00:00:00";
        if (t.length() >= 19) t = t.substring(0, 19);
        try {
            return LocalDateTime.parse(t, BD);
        } catch (Exception e) {
            return null;
        }
    }

    public static String corta(String texto) {
        LocalDateTime d = parsear(texto);
        if (d != null) return d.format(VISTA);
        return texto == null ? "" : texto;
    }
}
