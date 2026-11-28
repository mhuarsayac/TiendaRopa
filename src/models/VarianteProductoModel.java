package models;

public class VarianteProductoModel {
    private int idVariante;
    private int idProducto;
    private String talla;
    private String color;
    private int stock;

    public VarianteProductoModel(int idVariante, int idProducto, String talla, String color, int stock) {
        this.idVariante = idVariante;
        this.idProducto = idProducto;
        this.talla = talla;
        this.color = color;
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

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
    public void mostrarInformacion() {
        System.out.println("ID_VARIANTE: " + idVariante + " - ID_PRODUCTO: " + idProducto +
                " - TALLA: " + talla + " - COLOR: " + color + " - STOCK: " + stock);
    }
}
