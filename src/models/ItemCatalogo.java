package models;

import models.ProductoModel;

/** Una fila del catálogo: una variante (talla + color + stock) junto con los datos de su producto. */
public class ItemCatalogo {
    private final int idVariante;
    private final ProductoModel producto;
    private final String talla;
    private final String color;
    private final int stock;
    private final String categoria;
    private final String genero;

    public ItemCatalogo(int idVariante, ProductoModel producto, String talla, String color,
                        int stock, String categoria, String genero) {
        this.idVariante = idVariante;
        this.producto = producto;
        this.talla = talla;
        this.color = color;
        this.stock = stock;
        this.categoria = categoria;
        this.genero = genero;
    }

    public int getIdVariante() { return idVariante; }
    /** Filas del administrador para productos que aún no tienen talla/color (no se pueden vender ni ajustar). */
    public boolean isSinVariante() { return idVariante <= 0; }
    public ProductoModel getProducto() { return producto; }
    public String getTalla() { return talla; }
    public String getColor() { return color; }
    public int getStock() { return stock; }
    public String getCategoria() { return categoria; }
    public String getGenero() { return genero; }
    public String getCodigo() { return producto.getCodigo(); }
    public String getNombre() { return producto.getNombre(); }
    public String getDescripcion() { return producto.getDescripcion() == null ? "" : producto.getDescripcion(); }
    public double getPrecio() { return producto.getPrecio(); }
}
