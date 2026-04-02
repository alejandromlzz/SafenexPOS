package Modelo;

import java.time.LocalDateTime;

public class Compras {

    private int idCompra;
    private LocalDateTime fecha;
    private int idProveedor;
    private double totalGs;
    private String tipoPago;
    private String estado;
    private Integer idUsuario;
    private String observacion;
    private LocalDateTime creadoEn;

    public Compras() {}

    public Compras(int idCompra, LocalDateTime fecha, int idProveedor, double totalGs, String tipoPago, String estado, Integer idUsuario, String observacion, LocalDateTime creadoEn) {
        this.idCompra = idCompra;
        this.fecha = fecha;
        this.idProveedor = idProveedor;
        this.totalGs = totalGs;
        this.tipoPago = tipoPago;
        this.estado = estado;
        this.idUsuario = idUsuario;
        this.observacion = observacion;
        this.creadoEn = creadoEn;
    }

    public int getIdCompra() {
        return idCompra;
    }

    public void setIdCompra(int idCompra) {
        this.idCompra = idCompra;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public double getTotalGs() {
        return totalGs;
    }

    public void setTotalGs(double totalGs) {
        this.totalGs = totalGs;
    }

    public String getTipoPago() {
        return tipoPago;
    }

    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}