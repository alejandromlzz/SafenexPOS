package Modelo;

import java.time.LocalDateTime;

public class Ventas {

    private Integer idVenta;
    private LocalDateTime fecha;
    private Integer idCliente;
    private double totalGs;
    private String tipoPago;
    private double descuentoGs;
    private int diasCredito;
    private LocalDateTime fechaVencimiento;
    private Integer idUsuario;
    private Integer idVendedor;
    private String estadoDevolucion;
    private LocalDateTime actualizadoEn;
    private LocalDateTime actualizadoPor;
    private String estado;
    private String estadoPago;

    public Ventas() {}

    public Ventas(Integer idVenta, LocalDateTime fecha, Integer idCliente, double totalGs, String tipoPago, double descuentoGs, int diasCredito, LocalDateTime fechaVencimiento, Integer idUsuario, Integer idVendedor, String estadoDevolucion, LocalDateTime actualizadoEn, LocalDateTime actualizadoPor, String estado, String estadoPago) {
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.idCliente = idCliente;
        this.totalGs = totalGs;
        this.tipoPago = tipoPago;
        this.descuentoGs = descuentoGs;
        this.diasCredito = diasCredito;
        this.fechaVencimiento = fechaVencimiento;
        this.idUsuario = idUsuario;
        this.idVendedor = idVendedor;
        this.estadoDevolucion = estadoDevolucion;
        this.actualizadoEn = actualizadoEn;
        this.actualizadoPor = actualizadoPor;
        this.estado = estado;
        this.estadoPago = estadoPago;
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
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

    public double getDescuentoGs() {
        return descuentoGs;
    }

    public void setDescuentoGs(double descuentoGs) {
        this.descuentoGs = descuentoGs;
    }

    public int getDiasCredito() {
        return diasCredito;
    }

    public void setDiasCredito(int diasCredito) {
        this.diasCredito = diasCredito;
    }

    public LocalDateTime getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDateTime fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Integer getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(Integer idVendedor) {
        this.idVendedor = idVendedor;
    }

    public String getEstadoDevolucion() {
        return estadoDevolucion;
    }

    public void setEstadoDevolucion(String estadoDevolucion) {
        this.estadoDevolucion = estadoDevolucion;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }

    public LocalDateTime getActualizadoPor() {
        return actualizadoPor;
    }

    public void setActualizadoPor(LocalDateTime actualizadoPor) {
        this.actualizadoPor = actualizadoPor;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    } 

    @Override
    public String toString() {
        return "Ventas{" +
                "idVenta=" + idVenta +
                ", fecha=" + fecha +
                ", idCliente=" + idCliente +
                ", totalGs=" + totalGs +
                ", tipoPago='" + tipoPago + '\'' +
                ", idUsuario=" + idUsuario +
                ", idVendedor=" + idVendedor +
                ", estado=" + estado +
                ", estadoPago" + estadoPago +
                '}';
    }
}