package models;

public class BonoModel {
    private String idEmpleado;
    private String empleado;
    private int cantidadVentas;
    private double totalVentas;
    private double bono;

    public BonoModel(String idEmpleado, String empleado, int cantidadVentas, double totalVentas, double bono) {
        this.idEmpleado = idEmpleado;
        this.empleado = empleado;
        this.cantidadVentas = cantidadVentas;
        this.totalVentas = totalVentas;
        this.bono = bono;
    }

    public String getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(String idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getEmpleado() {
        return empleado;
    }

    public void setEmpleado(String empleado) {
        this.empleado = empleado;
    }

    public int getCantidadVentas() {
        return cantidadVentas;
    }

    public void setCantidadVentas(int cantidadVentas) {
        this.cantidadVentas = cantidadVentas;
    }

    public double getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(double totalVentas) {
        this.totalVentas = totalVentas;
    }

    public double getBono() {
        return bono;
    }

    public void setBono(double bono) {
        this.bono = bono;
    }

    public void mostrarInformacion() {
        System.out.println("ID_EMPLEADO: " + idEmpleado + " - EMPLEADO: " + empleado +
                " - CANTIDAD_VENTAS: " + cantidadVentas + " - TOTAL_VENTAS: " + totalVentas + " - BONO: " + bono);
    }
}
