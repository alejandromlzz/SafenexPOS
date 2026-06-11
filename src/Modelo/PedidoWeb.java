package Modelo;

public class PedidoWeb {

    private long id;
    private String clienteName;
    private String clienteTelefono;
    private String clienteDireccion;
    private String metodoPago;
    private double total;
    private String estado;
    private boolean procesado;
    private String createdAt;

    public PedidoWeb() {
    }

    public PedidoWeb(long id, String clienteName, String clienteTelefono, String clienteDireccion, String metodoPago, double total, String estado, boolean procesado, String createdAt) {
        this.id = id;
        this.clienteName = clienteName;
        this.clienteTelefono = clienteTelefono;
        this.clienteDireccion = clienteDireccion;
        this.metodoPago = metodoPago;
        this.total = total;
        this.estado = estado;
        this.procesado = procesado;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getClienteName() {
        return clienteName;
    }

    public void setClienteName(String clienteName) {
        this.clienteName = clienteName;
    }

    public String getClienteTelefono() {
        return clienteTelefono;
    }

    public void setClienteTelefono(String clienteTelefono) {
        this.clienteTelefono = clienteTelefono;
    }

    public String getClienteDireccion() {
        return clienteDireccion;
    }

    public void setClienteDireccion(String clienteDireccion) {
        this.clienteDireccion = clienteDireccion;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isProcesado() {
        return procesado;
    }

    public void setProcesado(boolean procesado) {
        this.procesado = procesado;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}