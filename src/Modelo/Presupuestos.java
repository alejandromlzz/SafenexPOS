package Modelo;

import java.time.LocalDateTime;

public class Presupuestos {
    private Integer idPresupuesto;
    private Integer idCliente;
    private String nombre;
    private double descuentoGs;
    private String tipoPago;
    private Integer idUsuario;
    private Integer idVendedor;
    private String estado;
    private String observacion;
    private LocalDateTime fechaCreacion;
    private double totalGs;

    public Presupuestos() {}

    public Presupuestos(Integer idPresupuesto, Integer idCliente, String nombre, double descuentoGs, String tipoPago, Integer idUsuario, Integer idVendedor, String estado, String observacion, LocalDateTime fechaCreacion, double totalGs) {
        this.idPresupuesto = idPresupuesto;
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.descuentoGs = descuentoGs;
        this.tipoPago = tipoPago;
        this.idUsuario = idUsuario;
        this.idVendedor = idVendedor;
        this.estado = estado;
        this.observacion = observacion;
        this.fechaCreacion = fechaCreacion;
        this.totalGs = totalGs;
    }

    public Integer getIdPresupuesto() {
        return idPresupuesto;
    }

    public void setIdPresupuesto(Integer idPresupuesto) {
        this.idPresupuesto = idPresupuesto;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getDescuentoGs() {
        return descuentoGs;
    }

    public void setDescuentoGs(double descuentoGs) {
        this.descuentoGs = descuentoGs;
    }

    public String getTipoPago() {
        return tipoPago;
    }

    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public double getTotalGs() {
        return totalGs;
    }

    public void setTotalGs(double totalGs) {
        this.totalGs = totalGs;
    }
}