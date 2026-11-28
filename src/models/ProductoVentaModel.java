package models;

// guardaremos el resultado del join entre producto y variante_producto
// y usarlo mientras se registra una venta
public class ProductoVentaModel {
    private int idVariante;
    private int idProducto;
    private String nombreProducto;
    private String talla;
    private String color;
    private double precio;
    private int stock;

    public ProductoVentaModel(int idVariante, int idProducto, String nombreProducto, String talla, String color, double precio, int stock) {
        this.idVariante = idVariante;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.talla = talla;
        this.color = color;
        this.precio = precio;
        this.stock = stock;
    }

    public int getIdVariante() {
        return idVariante;
    }

    public void setIdVariante(int idVariante) {
        this.idVariante = idVariante;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void mostrarInformacion() {
        System.out.println("ID_VARIANTE: " + idVariante + " - ID_PRODUCTO: " + idProducto +
                " - NOMBRE_PRODUCTO: " + nombreProducto + " - TALLA: " + talla + " - COLOR: " + color +
                " - PRECIO: " + precio + " - STOCK: " + stock);
    }
}
