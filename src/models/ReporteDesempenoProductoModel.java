package models;

public class ReporteDesempenoProductoModel {
    private int idProducto;
    private String codigo;
    private String producto;
    private String categoria;
    private String genero;
    private double precioLista;
    private int totalVariantes;
    private int stockTotal;
    private int unidadesVendidas;
    private double ingresosGenerados;
    private String estadoInventario;
    private String clasificacionVentas;
    private String participacionIngresos;

    public ReporteDesempenoProductoModel(int idProducto, String codigo, String producto, String categoria,
                                         String genero, double precioLista, int totalVariantes, int stockTotal,
                                         int unidadesVendidas, double ingresosGenerados, String estadoInventario,
                                         String clasificacionVentas, String participacionIngresos) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.producto = producto;
        this.categoria = categoria;
        this.genero = genero;
        this.precioLista = precioLista;
        this.totalVariantes = totalVariantes;
        this.stockTotal = stockTotal;
        this.unidadesVendidas = unidadesVendidas;
        this.ingresosGenerados = ingresosGenerados;
        this.estadoInventario = estadoInventario;
        this.clasificacionVentas = clasificacionVentas;
        this.participacionIngresos = participacionIngresos;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getProducto() {
        return producto;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getGenero() {
        return genero;
    }

    public double getPrecioLista() {
        return precioLista;
    }

    public int getTotalVariantes() {
        return totalVariantes;
    }

    public int getStockTotal() {
        return stockTotal;
    }

    public int getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public double getIngresosGenerados() {
        return ingresosGenerados;
    }

    public String getEstadoInventario() {
        return estadoInventario;
    }

    public String getClasificacionVentas() {
        return clasificacionVentas;
    }

    public String getParticipacionIngresos() {
        return participacionIngresos;
    }

    public void mostrarInformacion() {
        System.out.println("ID: " + idProducto + " | CODIGO: " + codigo + " | PRODUCTO: " + producto
                + " | CAT: " + categoria + " | GEN: " + genero + " | PRECIO: S/ " + precioLista
                + " | VARIANTES: " + totalVariantes + " | STOCK: " + stockTotal
                + " (" + estadoInventario + ") | VENDIDOS: " + unidadesVendidas
                + " | INGRESOS: S/ " + ingresosGenerados + " (" + participacionIngresos + ")"
                + " | RENDIMIENTO: " + clasificacionVentas);
    }
}
