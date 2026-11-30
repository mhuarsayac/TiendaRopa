package models;

/** Una línea del carrito. El subtotal usa ProductoModel.calcularPrecioVenta(cantidad) (descuento por volumen); VentaController lo recalcula al emitir. */
public class LineaCarrito {

    private final ItemCatalogo item;
    private int cantidad;

    public LineaCarrito(ItemCatalogo item, int cantidad) {
        this.item = item;
        this.cantidad = cantidad;
    }

    public ItemCatalogo getItem() { return item; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return item.getPrecio(); }

    public double getBruto() {
        return redondear(item.getPrecio() * cantidad);
    }

    public double getSubtotal() {
        if (cantidad > 0) {
            double s = item.getProducto().calcularPrecioVenta(cantidad);
            if (s >= 0) return s;
        }
        return getBruto();
    }

    public double getDescuento() {
        return redondear(getBruto() - getSubtotal());
    }

    static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
