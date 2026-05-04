package u4.tapproyecto2026.model;

public class VentaTabla {
    private int idVenta;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;
    private String fecha;

    public VentaTabla(int idVenta, String nombreProducto, int cantidad, double precioUnitario, double subtotal, String fecha) {
        this.idVenta = idVenta;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
        this.fecha = fecha;
    }

    public int getIdVenta() { return idVenta; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
    public String getFecha() { return fecha; }
}