package models;

import utils.Fechas;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Comprobante de una venta lista para mostrarse o imprimirse. */
public class Boleta {

    public static class Linea {
        public final String descripcion;
        public final String talla;
        public final String color;
        public final int cantidad;
        public final double precioUnitario;
        public final double subtotal;

        public Linea(String descripcion, String talla, String color, int cantidad,
                     double precioUnitario, double subtotal) {
            this.descripcion = descripcion;
            this.talla = talla;
            this.color = color;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }
    }

    private final int idVenta;
    private final String fechaHora;
    private final String vendedor;
    private final String cliente;
    private final String metodoPago;
    private final String estado;
    private final double total;
    private final List<Linea> lineas = new ArrayList<>();

    public Boleta(int idVenta, String fechaHora, String vendedor, String cliente,
                  String metodoPago, String estado, double total) {
        this.idVenta = idVenta;
        this.fechaHora = fechaHora;
        this.vendedor = vendedor;
        this.cliente = cliente;
        this.metodoPago = metodoPago;
        this.estado = estado;
        this.total = total;
    }

    public void agregar(Linea l) { lineas.add(l); }

    public int getIdVenta() { return idVenta; }
    public String getNumero() { return String.format("B-%06d", idVenta); }
    public String getFechaHora() { return fechaHora; }
    public String getVendedor() { return vendedor; }
    public String getCliente() { return cliente; }
    public String getMetodoPago() { return metodoPago; }
    public String getEstado() { return estado; }
    public double getTotal() { return total; }
    public List<Linea> getLineas() { return lineas; }

    public static String soles(double v) {
        return String.format(Locale.ROOT, "S/ %.2f", v);
    }

    public String aTexto() {
        final String raya = "-".repeat(52);
        StringBuilder sb = new StringBuilder();
        sb.append("              NON CONFORMIST\n");
        sb.append("         Boleta de venta ").append(getNumero()).append("\n");
        sb.append(raya).append("\n");
        sb.append(String.format("Fecha:    %s%n", Fechas.corta(fechaHora)));
        sb.append(String.format("Vendedor: %s%n", vendedor));
        sb.append(String.format("Cliente:  %s%n", cliente));
        sb.append(String.format("Pago:     %s%n", metodoPago));
        sb.append(String.format("Estado:   %s%n", estado));
        sb.append(raya).append("\n");
        sb.append(String.format("%-27s %4s %9s %9s%n", "Producto", "Cant", "P.Unit", "Subtotal"));
        for (Linea l : lineas) {
            String nombre = l.descripcion;
            if (nombre.length() > 27) nombre = nombre.substring(0, 26) + "…";
            sb.append(String.format(Locale.ROOT, "%-27s %4d %9.2f %9.2f%n", nombre, l.cantidad, l.precioUnitario, l.subtotal));
            sb.append(String.format("   Talla %s · %s%n", l.talla, l.color));
        }
        sb.append(raya).append("\n");
        sb.append(String.format(Locale.ROOT, "%-27s %24s%n", "TOTAL", soles(total)));
        sb.append(raya).append("\n");
        sb.append("        ¡Gracias por tu compra!\n");
        return sb.toString();
    }
}
