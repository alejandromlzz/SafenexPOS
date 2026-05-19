package Modelo;

public class ProductoPreview {
    private int idProducto;
    private String producto;
    private String modo;
    private long precioVenta;
    private double margenMinimo;
    private long precioA;
    private long precioB;
    private long precioC;
    private long precioMayorista;

    public ProductoPreview() {}

    public ProductoPreview(int idProducto, String producto, String modo, long precioVenta, double margenMinimo, long precioA, long precioB, long precioC, long precioMayorista) {
        this.idProducto = idProducto;
        this.producto = producto;
        this.modo = modo;
        this.precioVenta = precioVenta;
        this.margenMinimo = margenMinimo;
        this.precioA = precioA;
        this.precioB = precioB;
        this.precioC = precioC;
        this.precioMayorista = precioMayorista;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public String getModo() {
        return modo;
    }

    public void setModo(String modo) {
        this.modo = modo;
    }

    public long getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(long precioVenta) {
        this.precioVenta = precioVenta;
    }

    public double getMargenMinimo() {
        return margenMinimo;
    }

    public void setMargenMinimo(double margenMinimo) {
        this.margenMinimo = margenMinimo;
    }

    public long getPrecioA() {
        return precioA;
    }

    public void setPrecioA(long precioA) {
        this.precioA = precioA;
    }

    public long getPrecioB() {
        return precioB;
    }

    public void setPrecioB(long precioB) {
        this.precioB = precioB;
    }

    public long getPrecioC() {
        return precioC;
    }

    public void setPrecioC(long precioC) {
        this.precioC = precioC;
    }

    public long getPrecioMayorista() {
        return precioMayorista;
    }

    public void setPrecioMayorista(long precioMayorista) {
        this.precioMayorista = precioMayorista;
    }
}